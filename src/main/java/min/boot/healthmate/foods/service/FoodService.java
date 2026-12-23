package min.boot.healthmate.foods.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.foods.dto.FoodDto;
import min.boot.healthmate.foods.entity.Food;
import min.boot.healthmate.foods.repository.FoodRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 음식의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class FoodService {

    // 음식의 허용된 조회 범위에 검색·정렬·페이징 조건을 적용합니다.
    @Transactional(readOnly = true)
    public Page<FoodDto> searchFoods(Long memberId, String keyword, String direction, int page, int size) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(BAD_REQUEST, "page는 0 이상, size는 1~100이어야 하며 조회 시작 위치가 너무 크면 안 됩니다.");
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new ResponseStatusException(BAD_REQUEST, "sort는 asc 또는 desc여야 합니다.");
        }
        Sort.Direction order = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        // 정렬 필드와 페이지 번호·크기를 조회 조건으로 구성합니다.
        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(new Sort.Order(order, "foodName").ignoreCase(), Sort.Order.asc("foodId")));
        String term = keyword == null ? "" : keyword.trim();

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            Page<Food> result;
            if (term.isEmpty()) {
                result = foodRepository.findByIsPublicTrueOrCreatedByMemberId(memberId, pageable);
            } else {
                result = foodRepository.findByFoodNameContainingIgnoreCaseAndIsPublicTrueOrFoodNameContainingIgnoreCaseAndCreatedByMemberId(
                        term, term, memberId, pageable);
            }
            return result.map(this::toSearchDto);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "검색 결과를 조회할 수 없습니다.");
        }
    }

    // 검색 결과에 포함할 Entity 값을 DTO에 옮깁니다.
    private FoodDto toSearchDto(Food food) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        FoodDto foodDto = new FoodDto();
        foodDto.setFoodId(food.getFoodId());
        foodDto.setFoodName(food.getFoodName());
        foodDto.setFoodCategory(food.getFoodCategory());
        foodDto.setServingSizeG(food.getServingSizeG());
        foodDto.setCaloriesKcal(food.getCaloriesKcal());
        foodDto.setCarbohydrateG(food.getCarbohydrateG());
        foodDto.setProteinG(food.getProteinG());
        foodDto.setFatG(food.getFatG());
        foodDto.setSugarG(food.getSugarG());
        foodDto.setSodiumMg(food.getSodiumMg());
        foodDto.setIsPublic(food.getIsPublic());
        foodDto.setCreatedByMemberId(food.getCreatedByMemberId());
        foodDto.setCreatedAt(food.getCreatedAt());
        foodDto.setUpdatedAt(food.getUpdatedAt());
        return foodDto;
    }


    // 숫자 입력값의 허용 범위를 검사하는 기준값입니다.
    private static final BigDecimal MAX_NUTRITION_VALUE = new BigDecimal("999999.99");

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final FoodRepository foodRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 음식 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<FoodDto> findAllFoods() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<Food> foods = foodRepository.findByIsPublicTrueOrCreatedByMemberId(userDetailsService.memberId(), Pageable.unpaged()).getContent();
            List<FoodDto> foodDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (Food food : foods) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                FoodDto foodDto = new FoodDto();
                foodDto.setFoodId(food.getFoodId());
                foodDto.setFoodName(food.getFoodName());
                foodDto.setFoodCategory(food.getFoodCategory());
                foodDto.setServingSizeG(food.getServingSizeG());
                foodDto.setCaloriesKcal(food.getCaloriesKcal());
                foodDto.setCarbohydrateG(food.getCarbohydrateG());
                foodDto.setProteinG(food.getProteinG());
                foodDto.setFatG(food.getFatG());
                foodDto.setSugarG(food.getSugarG());
                foodDto.setSodiumMg(food.getSodiumMg());
                foodDto.setIsPublic(food.getIsPublic());
                foodDto.setCreatedByMemberId(food.getCreatedByMemberId());
                foodDto.setCreatedAt(food.getCreatedAt());
                foodDto.setUpdatedAt(food.getUpdatedAt());
                foodDtos.add(foodDto);
            }

            return foodDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "음식 목록을 조회할 수 없습니다."
            );
        }
    }

    // 음식 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public FoodDto findFoodById(Long foodId) {
        if (foodId == null || foodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            Food food = foodRepository.findById(foodId).orElse(null);
            if (food == null) {
                throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + foodId);
            }
            // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
            requireReadable(food.getCreatedByMemberId(), food.getIsPublic());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            FoodDto foodDto = new FoodDto();
            foodDto.setFoodId(food.getFoodId());
            foodDto.setFoodName(food.getFoodName());
            foodDto.setFoodCategory(food.getFoodCategory());
            foodDto.setServingSizeG(food.getServingSizeG());
            foodDto.setCaloriesKcal(food.getCaloriesKcal());
            foodDto.setCarbohydrateG(food.getCarbohydrateG());
            foodDto.setProteinG(food.getProteinG());
            foodDto.setFatG(food.getFatG());
            foodDto.setSugarG(food.getSugarG());
            foodDto.setSodiumMg(food.getSodiumMg());
            foodDto.setIsPublic(food.getIsPublic());
            foodDto.setCreatedByMemberId(food.getCreatedByMemberId());
            foodDto.setCreatedAt(food.getCreatedAt());
            foodDto.setUpdatedAt(food.getUpdatedAt());
            return foodDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "음식 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 음식을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public FoodDto insertFood(FoodDto foodDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (foodDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "음식 정보가 필요합니다.");
        }
        foodDto.setCreatedByMemberId(creator(foodDto.getCreatedByMemberId()));
        if (foodDto.getFoodName() == null || foodDto.getFoodName().trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "food_name은 필수입니다.");
        }
        if (foodDto.getFoodName().trim().length() > 150) {
            throw new ResponseStatusException(BAD_REQUEST, "food_name은 150자 이하여야 합니다.");
        }
        if (foodDto.getFoodCategory() != null && foodDto.getFoodCategory().trim().length() > 50) {
            throw new ResponseStatusException(BAD_REQUEST, "food_category는 50자 이하여야 합니다.");
        }
        if (foodDto.getCreatedByMemberId() != null && foodDto.getCreatedByMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "created_by_member_id는 양수여야 합니다.");
        }

        if (foodDto.getServingSizeG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "serving_size_g" + "는 필수입니다.");

        }
        if (foodDto.getServingSizeG() != null && foodDto.getServingSizeG().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_size_g" + "는 0보다 커야 합니다.");
        }
        if (foodDto.getServingSizeG() != null && (foodDto.getServingSizeG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getServingSizeG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "serving_size_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getCaloriesKcal() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "calories_kcal" + "는 필수입니다.");

        }
        if (foodDto.getCaloriesKcal() != null && foodDto.getCaloriesKcal().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "calories_kcal" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getCaloriesKcal() != null && (foodDto.getCaloriesKcal().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getCaloriesKcal().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "calories_kcal" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getCarbohydrateG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "carbohydrate_g" + "는 필수입니다.");

        }
        if (foodDto.getCarbohydrateG() != null && foodDto.getCarbohydrateG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "carbohydrate_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getCarbohydrateG() != null && (foodDto.getCarbohydrateG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getCarbohydrateG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "carbohydrate_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getProteinG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "protein_g" + "는 필수입니다.");

        }
        if (foodDto.getProteinG() != null && foodDto.getProteinG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "protein_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getProteinG() != null && (foodDto.getProteinG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getProteinG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "protein_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getFatG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "fat_g" + "는 필수입니다.");

        }
        if (foodDto.getFatG() != null && foodDto.getFatG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "fat_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getFatG() != null && (foodDto.getFatG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getFatG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "fat_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getSugarG() != null && foodDto.getSugarG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "sugar_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getSugarG() != null && (foodDto.getSugarG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getSugarG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "sugar_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getSodiumMg() != null && foodDto.getSodiumMg().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "sodium_mg" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getSodiumMg() != null && (foodDto.getSodiumMg().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getSodiumMg().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "sodium_mg" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }

        if (foodDto.getCreatedByMemberId() != null && !memberRepository.existsById(foodDto.getCreatedByMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. created_by_member_id=" + foodDto.getCreatedByMemberId());
        }

        Boolean isPublic = foodDto.getIsPublic();
        if (isPublic == null) {
            isPublic = true;
        }
        if (foodDto.getCreatedByMemberId() == null && !isPublic) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "작성 회원이 없는 기본 음식은 공개 상태여야 합니다."
            );
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        Food food = new Food();
        food.setFoodName(foodDto.getFoodName().trim());
        food.setFoodCategory(trimToNull(foodDto.getFoodCategory()));
        food.setServingSizeG(foodDto.getServingSizeG());
        food.setCaloriesKcal(foodDto.getCaloriesKcal());
        food.setCarbohydrateG(foodDto.getCarbohydrateG());
        food.setProteinG(foodDto.getProteinG());
        food.setFatG(foodDto.getFatG());
        food.setSugarG(foodDto.getSugarG());
        food.setSodiumMg(foodDto.getSodiumMg());
        food.setIsPublic(isPublic);
        food.setCreatedByMemberId(foodDto.getCreatedByMemberId());
        food.setCreatedAt(now);
        food.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Food savedFood = foodRepository.save(food);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            foodRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            FoodDto savedFoodDto = new FoodDto();
            savedFoodDto.setFoodId(savedFood.getFoodId());
            savedFoodDto.setFoodName(savedFood.getFoodName());
            savedFoodDto.setFoodCategory(savedFood.getFoodCategory());
            savedFoodDto.setServingSizeG(savedFood.getServingSizeG());
            savedFoodDto.setCaloriesKcal(savedFood.getCaloriesKcal());
            savedFoodDto.setCarbohydrateG(savedFood.getCarbohydrateG());
            savedFoodDto.setProteinG(savedFood.getProteinG());
            savedFoodDto.setFatG(savedFood.getFatG());
            savedFoodDto.setSugarG(savedFood.getSugarG());
            savedFoodDto.setSodiumMg(savedFood.getSodiumMg());
            savedFoodDto.setIsPublic(savedFood.getIsPublic());
            savedFoodDto.setCreatedByMemberId(savedFood.getCreatedByMemberId());
            savedFoodDto.setCreatedAt(savedFood.getCreatedAt());
            savedFoodDto.setUpdatedAt(savedFood.getUpdatedAt());
            return savedFoodDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "음식 정보가 데이터베이스 제약조건과 충돌합니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "음식을 등록할 수 없습니다."
            );
        }
    }

    // 기존 음식을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public FoodDto updateFood(Long foodId, FoodDto foodDto) {
        if (foodId == null || foodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Food food = foodRepository.findById(foodId).orElse(null);
        if (food == null) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + foodId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(food.getCreatedByMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (foodDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "음식 정보가 필요합니다.");
        }
        foodDto.setCreatedByMemberId(creator(foodDto.getCreatedByMemberId()));
        if (foodDto.getFoodName() == null || foodDto.getFoodName().trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "food_name은 필수입니다.");
        }
        if (foodDto.getFoodName().trim().length() > 150) {
            throw new ResponseStatusException(BAD_REQUEST, "food_name은 150자 이하여야 합니다.");
        }
        if (foodDto.getFoodCategory() != null && foodDto.getFoodCategory().trim().length() > 50) {
            throw new ResponseStatusException(BAD_REQUEST, "food_category는 50자 이하여야 합니다.");
        }
        if (foodDto.getCreatedByMemberId() != null && foodDto.getCreatedByMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "created_by_member_id는 양수여야 합니다.");
        }

        if (foodDto.getServingSizeG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "serving_size_g" + "는 필수입니다.");

        }
        if (foodDto.getServingSizeG() != null && foodDto.getServingSizeG().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_size_g" + "는 0보다 커야 합니다.");
        }
        if (foodDto.getServingSizeG() != null && (foodDto.getServingSizeG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getServingSizeG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "serving_size_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getCaloriesKcal() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "calories_kcal" + "는 필수입니다.");

        }
        if (foodDto.getCaloriesKcal() != null && foodDto.getCaloriesKcal().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "calories_kcal" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getCaloriesKcal() != null && (foodDto.getCaloriesKcal().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getCaloriesKcal().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "calories_kcal" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getCarbohydrateG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "carbohydrate_g" + "는 필수입니다.");

        }
        if (foodDto.getCarbohydrateG() != null && foodDto.getCarbohydrateG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "carbohydrate_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getCarbohydrateG() != null && (foodDto.getCarbohydrateG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getCarbohydrateG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "carbohydrate_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getProteinG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "protein_g" + "는 필수입니다.");

        }
        if (foodDto.getProteinG() != null && foodDto.getProteinG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "protein_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getProteinG() != null && (foodDto.getProteinG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getProteinG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "protein_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getFatG() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "fat_g" + "는 필수입니다.");

        }
        if (foodDto.getFatG() != null && foodDto.getFatG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "fat_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getFatG() != null && (foodDto.getFatG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getFatG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "fat_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getSugarG() != null && foodDto.getSugarG().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "sugar_g" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getSugarG() != null && (foodDto.getSugarG().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getSugarG().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "sugar_g" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getSodiumMg() != null && foodDto.getSodiumMg().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "sodium_mg" + "는 0 이상이어야 합니다.");
        }
        if (foodDto.getSodiumMg() != null && (foodDto.getSodiumMg().compareTo(MAX_NUTRITION_VALUE) > 0 || foodDto.getSodiumMg().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "sodium_mg" + "는 정수 6자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (foodDto.getCreatedByMemberId() != null && !memberRepository.existsById(foodDto.getCreatedByMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. created_by_member_id=" + foodDto.getCreatedByMemberId());
        }

        Boolean isPublic = foodDto.getIsPublic();
        if (isPublic == null) {
            isPublic = true;
        }
        if (foodDto.getCreatedByMemberId() == null && !isPublic) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "작성 회원이 없는 기본 음식은 공개 상태여야 합니다."
            );
        }

        food.setFoodName(foodDto.getFoodName().trim());
        food.setFoodCategory(trimToNull(foodDto.getFoodCategory()));
        food.setServingSizeG(foodDto.getServingSizeG());
        food.setCaloriesKcal(foodDto.getCaloriesKcal());
        food.setCarbohydrateG(foodDto.getCarbohydrateG());
        food.setProteinG(foodDto.getProteinG());
        food.setFatG(foodDto.getFatG());
        food.setSugarG(foodDto.getSugarG());
        food.setSodiumMg(foodDto.getSodiumMg());
        food.setIsPublic(isPublic);
        food.setCreatedByMemberId(foodDto.getCreatedByMemberId());
        food.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Food savedFood = foodRepository.save(food);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            foodRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            FoodDto savedFoodDto = new FoodDto();
            savedFoodDto.setFoodId(savedFood.getFoodId());
            savedFoodDto.setFoodName(savedFood.getFoodName());
            savedFoodDto.setFoodCategory(savedFood.getFoodCategory());
            savedFoodDto.setServingSizeG(savedFood.getServingSizeG());
            savedFoodDto.setCaloriesKcal(savedFood.getCaloriesKcal());
            savedFoodDto.setCarbohydrateG(savedFood.getCarbohydrateG());
            savedFoodDto.setProteinG(savedFood.getProteinG());
            savedFoodDto.setFatG(savedFood.getFatG());
            savedFoodDto.setSugarG(savedFood.getSugarG());
            savedFoodDto.setSodiumMg(savedFood.getSodiumMg());
            savedFoodDto.setIsPublic(savedFood.getIsPublic());
            savedFoodDto.setCreatedByMemberId(savedFood.getCreatedByMemberId());
            savedFoodDto.setCreatedAt(savedFood.getCreatedAt());
            savedFoodDto.setUpdatedAt(savedFood.getUpdatedAt());
            return savedFoodDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "음식 정보가 데이터베이스 제약조건과 충돌합니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "음식을 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 음식의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteFood(Long foodId) {
        if (foodId == null || foodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!foodRepository.existsById(foodId)) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + foodId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Food food = foodRepository.findById(foodId).orElse(null);
        if (food == null) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + foodId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(food.getCreatedByMemberId());
        if (food.getCreatedByMemberId() == null) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "개발자 기본 제공 음식은 삭제할 수 없습니다."
            );
        }

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            foodRepository.deleteById(foodId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            foodRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "개인 음식, 식단 또는 레시피에서 사용 중인 음식은 삭제할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "음식을 삭제할 수 없습니다."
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

    // 등록자 번호가 전달되면 본인인지 검사하고, 생략되면 로그인 회원 번호를 사용합니다.
    private Long creator(Long requestedId) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        if (requestedId != null) return requestedMember(requestedId);
        return userDetailsService.memberId();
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
}
