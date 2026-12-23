package min.boot.healthmate.member_foods.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.member_foods.dto.MemberFoodDto;
import min.boot.healthmate.member_foods.entity.MemberFood;
import min.boot.healthmate.member_foods.repository.MemberFoodRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import min.boot.healthmate.foods.repository.FoodRepository;
import min.boot.healthmate.foods.entity.Food;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 내 음식의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class MemberFoodService {

    // 숫자 입력값의 허용 범위를 검사하는 기준값입니다.
    private static final BigDecimal MAX_SERVING_VALUE = new BigDecimal("999999.99");

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberFoodRepository memberFoodRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;
    // 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final FoodRepository foodRepository;

    // 내 음식의 허용된 조회 범위에 검색·정렬·페이징 조건을 적용합니다.
    @Transactional(readOnly = true)
    public Page<MemberFoodDto> searchMemberFoods(Long memberId, String keyword, String sort, int page, int size) {
        return searchMemberFoods(memberId, keyword, sort, page, size, false);
    }

    // 본인 즐겨찾기 음식만 검색·정렬하고 페이지 단위로 반환합니다.
    @Transactional(readOnly = true)
    public Page<MemberFoodDto> searchFavorites(Long memberId, String keyword, String sort, int page, int size) {
        return searchMemberFoods(memberId, keyword, sort, page, size, true);
    }

    // 내 음식의 허용된 조회 범위에 검색·정렬·페이징 조건을 적용합니다.
    private Page<MemberFoodDto> searchMemberFoods(
            Long memberId, String keyword, String sort, int page, int size, boolean favoritesOnly
    ) {
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "page는 0 이상, size는 1~100이어야 합니다.");
        }
        if (!"asc".equalsIgnoreCase(sort) && !"desc".equalsIgnoreCase(sort)) {
            throw new ResponseStatusException(BAD_REQUEST, "sort는 asc 또는 desc여야 합니다.");
        }

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
            memberId = requestedMember(memberId);
            List<MemberFood> memberFoods = favoritesOnly
                    ? memberFoodRepository.findByMemberIdAndIsFavoriteTrue(memberId)
                    : memberFoodRepository.findByMemberId(memberId);
            List<Long> foodIds = new ArrayList<>();
            for (MemberFood memberFood : memberFoods) {
                foodIds.add(memberFood.getFoodId());
            }
            Map<Long, String> foodNames = new HashMap<>();
            for (Food food : foodRepository.findAllById(foodIds)) {
                if (Boolean.TRUE.equals(food.getIsPublic()) || memberId.equals(food.getCreatedByMemberId())) {
                    foodNames.put(food.getFoodId(), food.getFoodName().toLowerCase(Locale.ROOT));
                }
            }

            String term = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
            List<MemberFood> matches = new ArrayList<>();
            for (MemberFood memberFood : memberFoods) {
                String name = foodNames.getOrDefault(memberFood.getFoodId(), "");
                String nickname = memberFood.getNickname();
                if (name.contains(term) || (nickname != null && nickname.toLowerCase(Locale.ROOT).contains(term))) {
                    matches.add(memberFood);
                }
            }
            Comparator<MemberFood> byName = Comparator.comparing(
                    memberFood -> foodNames.getOrDefault(memberFood.getFoodId(), ""));
            if ("desc".equalsIgnoreCase(sort)) {
                byName = byName.reversed();
            }
            matches.sort(byName.thenComparing(MemberFood::getMemberFoodId));

            // 정렬 필드와 페이지 번호·크기를 조회 조건으로 구성합니다.
            PageRequest pageable = PageRequest.of(page, size);
            int from = (int) Math.min(pageable.getOffset(), matches.size());
            int to = (int) Math.min((long) from + size, matches.size());
            List<MemberFoodDto> result = new ArrayList<>();
            for (MemberFood memberFood : matches.subList(from, to)) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MemberFoodDto dto = new MemberFoodDto();
                dto.setMemberFoodId(memberFood.getMemberFoodId());
                dto.setMemberId(memberFood.getMemberId());
                dto.setFoodId(memberFood.getFoodId());
                dto.setNickname(memberFood.getNickname());
                dto.setDefaultServingG(memberFood.getDefaultServingG());
                dto.setIsFavorite(memberFood.getIsFavorite());
                dto.setCreatedAt(memberFood.getCreatedAt());
                result.add(dto);
            }
            return new PageImpl<>(result, pageable, matches.size());
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "개인 음식을 검색할 수 없습니다.");
        }
    }

    // 본인이 즐겨찾기로 등록한 음식 번호만 반환합니다.
    @Transactional(readOnly = true)
    public List<Long> findFavoriteFoodIds(Long memberId) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            List<Long> foodIds = new ArrayList<>();
            for (MemberFood favorite : memberFoodRepository.findByMemberIdAndIsFavoriteTrue(memberId)) {
                foodIds.add(favorite.getFoodId());
            }
            return foodIds;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "즐겨찾기 상태를 조회할 수 없습니다.");
        }
    }

    // 회원·음식 연결을 찾아 즐겨찾기 상태를 변경하며 기존 별칭과 섭취량은 보존합니다.
    @Transactional
    public void setFavorite(Long memberId, Long foodId, boolean favorite) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0 || foodId == null || foodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "회원 번호와 음식 번호는 양수여야 합니다.");
        }
        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            MemberFood memberFood = memberFoodRepository.findByMemberIdAndFoodId(memberId, foodId).orElse(null);
            if (favorite) {
                Food food = foodRepository.findById(foodId).orElse(null);
                if (food == null || (!Boolean.TRUE.equals(food.getIsPublic())
                        && !memberId.equals(food.getCreatedByMemberId()))) {
                    throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다.");
                }
                if (memberFood == null) {
                    memberFood = new MemberFood();
                    memberFood.setMemberId(memberId);
                    memberFood.setFoodId(foodId);
                    memberFood.setCreatedAt(LocalDateTime.now());
                }
            } else if (memberFood == null) {
                return;
            }
            if (!Boolean.valueOf(favorite).equals(memberFood.getIsFavorite())) {
                memberFood.setIsFavorite(favorite);
                memberFoodRepository.save(memberFood);
                // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
                memberFoodRepository.flush();
            }
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "즐겨찾기 상태가 변경되었습니다. 다시 조회해 주세요.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "즐겨찾기를 변경할 수 없습니다.");
        }
    }

    // 현재 회원이 조회할 수 있는 내 음식 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<MemberFoodDto> findAllMemberFoods() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<MemberFood> memberFoods = memberFoodRepository.findByMemberId(userDetailsService.memberId());
            List<MemberFoodDto> memberFoodDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (MemberFood memberFood : memberFoods) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MemberFoodDto memberFoodDto = new MemberFoodDto();
                memberFoodDto.setMemberFoodId(memberFood.getMemberFoodId());
                memberFoodDto.setMemberId(memberFood.getMemberId());
                memberFoodDto.setFoodId(memberFood.getFoodId());
                memberFoodDto.setNickname(memberFood.getNickname());
                memberFoodDto.setDefaultServingG(memberFood.getDefaultServingG());
                memberFoodDto.setIsFavorite(memberFood.getIsFavorite());
                memberFoodDto.setCreatedAt(memberFood.getCreatedAt());
                memberFoodDtos.add(memberFoodDto);
            }

            return memberFoodDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "개인 음식 목록을 조회할 수 없습니다."
            );
        }
    }

    // 내 음식 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public MemberFoodDto findMemberFoodById(Long memberFoodId) {
        if (memberFoodId == null || memberFoodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_food_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            MemberFood memberFood = memberFoodRepository.findById(memberFoodId).orElse(null);
            if (memberFood == null) {
                throw new ResponseStatusException(NOT_FOUND, "개인 음식을 찾을 수 없습니다. member_food_id=" + memberFoodId);
            }
            // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
            requireOwner(memberFood.getMemberId());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MemberFoodDto memberFoodDto = new MemberFoodDto();
            memberFoodDto.setMemberFoodId(memberFood.getMemberFoodId());
            memberFoodDto.setMemberId(memberFood.getMemberId());
            memberFoodDto.setFoodId(memberFood.getFoodId());
            memberFoodDto.setNickname(memberFood.getNickname());
            memberFoodDto.setDefaultServingG(memberFood.getDefaultServingG());
            memberFoodDto.setIsFavorite(memberFood.getIsFavorite());
            memberFoodDto.setCreatedAt(memberFood.getCreatedAt());
            return memberFoodDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "개인 음식 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 내 음식을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public MemberFoodDto insertMemberFood(MemberFoodDto memberFoodDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (memberFoodDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "개인 음식 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberFoodDto.setMemberId(requestedMember(memberFoodDto.getMemberId()));
        if (memberFoodDto.getMemberId() == null || memberFoodDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (memberFoodDto.getFoodId() == null || memberFoodDto.getFoodId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        if (memberFoodDto.getNickname() != null
                && memberFoodDto.getNickname().trim().length() > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "nickname은 100자 이하여야 합니다.");
        }
        if (memberFoodDto.getDefaultServingG() != null) {
            if (memberFoodDto.getDefaultServingG().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(
                        BAD_REQUEST,
                        "default_serving_g는 0보다 커야 합니다."
                );
            }
            if (memberFoodDto.getDefaultServingG().compareTo(MAX_SERVING_VALUE) > 0
                    || memberFoodDto.getDefaultServingG().scale() > 2) {
                throw new ResponseStatusException(
                        BAD_REQUEST,
                        "default_serving_g는 정수 6자리와 소수 2자리 이하여야 합니다."
                );
            }
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberFoodDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberFoodDto.getMemberId());
        }
        requireFood(memberFoodDto.getFoodId());
        if (!foodRepository.existsById(memberFoodDto.getFoodId())) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + memberFoodDto.getFoodId());
        }

        MemberFood memberFood = new MemberFood();
        memberFood.setMemberId(memberFoodDto.getMemberId());
        memberFood.setFoodId(memberFoodDto.getFoodId());
        memberFood.setNickname(trimToNull(memberFoodDto.getNickname()));
        memberFood.setDefaultServingG(memberFoodDto.getDefaultServingG());
        memberFood.setIsFavorite(
                memberFoodDto.getIsFavorite() == null ? false : memberFoodDto.getIsFavorite()
        );
        memberFood.setCreatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            MemberFood savedMemberFood = memberFoodRepository.save(memberFood);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            memberFoodRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MemberFoodDto savedMemberFoodDto = new MemberFoodDto();
            savedMemberFoodDto.setMemberFoodId(savedMemberFood.getMemberFoodId());
            savedMemberFoodDto.setMemberId(savedMemberFood.getMemberId());
            savedMemberFoodDto.setFoodId(savedMemberFood.getFoodId());
            savedMemberFoodDto.setNickname(savedMemberFood.getNickname());
            savedMemberFoodDto.setDefaultServingG(savedMemberFood.getDefaultServingG());
            savedMemberFoodDto.setIsFavorite(savedMemberFood.getIsFavorite());
            savedMemberFoodDto.setCreatedAt(savedMemberFood.getCreatedAt());
            return savedMemberFoodDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "같은 회원과 음식 조합은 중복 등록할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "개인 음식을 등록할 수 없습니다."
            );
        }
    }

    // 기존 내 음식을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public MemberFoodDto updateMemberFood(Long memberFoodId, MemberFoodDto memberFoodDto) {
        if (memberFoodId == null || memberFoodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_food_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        MemberFood memberFood = memberFoodRepository.findById(memberFoodId).orElse(null);
        if (memberFood == null) {
            throw new ResponseStatusException(NOT_FOUND, "개인 음식을 찾을 수 없습니다. member_food_id=" + memberFoodId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(memberFood.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (memberFoodDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "개인 음식 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberFoodDto.setMemberId(requestedMember(memberFoodDto.getMemberId()));
        if (memberFoodDto.getMemberId() == null || memberFoodDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (memberFoodDto.getFoodId() == null || memberFoodDto.getFoodId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        if (memberFoodDto.getNickname() != null
                && memberFoodDto.getNickname().trim().length() > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "nickname은 100자 이하여야 합니다.");
        }
        if (memberFoodDto.getDefaultServingG() != null) {
            if (memberFoodDto.getDefaultServingG().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(
                        BAD_REQUEST,
                        "default_serving_g는 0보다 커야 합니다."
                );
            }
            if (memberFoodDto.getDefaultServingG().compareTo(MAX_SERVING_VALUE) > 0
                    || memberFoodDto.getDefaultServingG().scale() > 2) {
                throw new ResponseStatusException(
                        BAD_REQUEST,
                        "default_serving_g는 정수 6자리와 소수 2자리 이하여야 합니다."
                );
            }
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberFoodDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberFoodDto.getMemberId());
        }
        requireFood(memberFoodDto.getFoodId());
        if (!foodRepository.existsById(memberFoodDto.getFoodId())) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + memberFoodDto.getFoodId());
        }

        memberFood.setMemberId(memberFoodDto.getMemberId());
        memberFood.setFoodId(memberFoodDto.getFoodId());
        memberFood.setNickname(trimToNull(memberFoodDto.getNickname()));
        memberFood.setDefaultServingG(memberFoodDto.getDefaultServingG());
        memberFood.setIsFavorite(
                memberFoodDto.getIsFavorite() == null ? false : memberFoodDto.getIsFavorite()
        );

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            MemberFood savedMemberFood = memberFoodRepository.save(memberFood);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            memberFoodRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MemberFoodDto savedMemberFoodDto = new MemberFoodDto();
            savedMemberFoodDto.setMemberFoodId(savedMemberFood.getMemberFoodId());
            savedMemberFoodDto.setMemberId(savedMemberFood.getMemberId());
            savedMemberFoodDto.setFoodId(savedMemberFood.getFoodId());
            savedMemberFoodDto.setNickname(savedMemberFood.getNickname());
            savedMemberFoodDto.setDefaultServingG(savedMemberFood.getDefaultServingG());
            savedMemberFoodDto.setIsFavorite(savedMemberFood.getIsFavorite());
            savedMemberFoodDto.setCreatedAt(savedMemberFood.getCreatedAt());
            return savedMemberFoodDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "같은 회원과 음식 조합은 중복 등록할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "개인 음식을 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 내 음식의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteMemberFood(Long memberFoodId) {
        if (memberFoodId == null || memberFoodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_food_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberFoodRepository.existsById(memberFoodId)) {
            throw new ResponseStatusException(NOT_FOUND, "개인 음식을 찾을 수 없습니다. member_food_id=" + memberFoodId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        MemberFood memberFood = memberFoodRepository.findById(memberFoodId).orElse(null);
        if (memberFood == null) {
            throw new ResponseStatusException(NOT_FOUND, "개인 음식을 찾을 수 없습니다. member_food_id=" + memberFoodId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(memberFood.getMemberId());

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            memberFoodRepository.deleteById(memberFoodId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            memberFoodRepository.flush();
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "개인 음식을 삭제할 수 없습니다."
            );
        }
    }




    // 문자열의 앞뒤 공백을 제거하고 빈 입력은 null로 정리합니다.
    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    // 요청한 회원 번호가 로그인한 회원의 번호와 일치하는지 확인합니다.
    private Long requestedMember(Long requestedId) {
        if (requestedId == null || requestedId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        Long currentMemberId = userDetailsService.memberId();
        if (!currentMemberId.equals(requestedId)) {
            throw new ResponseStatusException(FORBIDDEN, "본인의 데이터만 관리할 수 있습니다.");
        }
        return currentMemberId;
    }

    // 기록의 소유자가 로그인 회원인지 확인하고, 다른 회원이면 403 오류를 발생시킵니다.
    private void requireOwner(Long ownerId) {
        if (!userDetailsService.memberId().equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "본인의 데이터만 관리할 수 있습니다.");
        }
    }

    // 공개 항목 또는 본인 항목만 조회할 수 있도록 확인합니다.
    private void requireReadable(Long ownerId, Boolean isPublic) {
        Long currentMemberId = userDetailsService.memberId();
        if (!Boolean.TRUE.equals(isPublic) && !currentMemberId.equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "조회 권한이 없습니다.");
        }
    }

    // 음식의 존재 여부와 공개 범위 또는 소유권을 확인합니다.
    private void requireFood(Long foodId) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Food food = foodRepository.findById(foodId).orElse(null);
        if (food == null) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다.");
        }
        // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
        requireReadable(food.getCreatedByMemberId(), food.getIsPublic());
    }
}
