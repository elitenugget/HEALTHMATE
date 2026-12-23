package min.boot.healthmate.meal_diaries.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.meal_diaries.dto.MealDiaryDto;
import min.boot.healthmate.meal_diaries.entity.MealDiary;
import min.boot.healthmate.meal_diaries.repository.MealDiaryRepository;
import min.boot.healthmate.meal_diary_foods.entity.MealDiaryFood;
import min.boot.healthmate.meal_diary_foods.repository.MealDiaryFoodRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 식단 기록의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class MealDiaryService {

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 식단 기록 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MealDiaryRepository mealDiaryRepository;
    // 식단의 섭취 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MealDiaryFoodRepository mealDiaryFoodRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> MEAL_TYPES = Set.of(
            "BREAKFAST",
            "LUNCH",
            "DINNER",
            "SNACK"
    );

    // 현재 회원이 조회할 수 있는 식단 기록 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<MealDiaryDto> findAllMealDiaries() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<MealDiary> mealDiaries = mealDiaryRepository.findByMemberIdOrderByMealDateAscMealTimeAsc(userDetailsService.memberId());
            List<MealDiaryDto> mealDiaryDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (MealDiary mealDiary : mealDiaries) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MealDiaryDto mealDiaryDto = new MealDiaryDto();
                mealDiaryDto.setMealDiaryId(mealDiary.getMealDiaryId());
                mealDiaryDto.setMemberId(mealDiary.getMemberId());
                mealDiaryDto.setMealDate(mealDiary.getMealDate());
                mealDiaryDto.setMealType(mealDiary.getMealType());
                mealDiaryDto.setMealTime(mealDiary.getMealTime());
                mealDiaryDto.setMemo(mealDiary.getMemo());
                mealDiaryDto.setCreatedAt(mealDiary.getCreatedAt());
                mealDiaryDto.setUpdatedAt(mealDiary.getUpdatedAt());
                mealDiaryDtos.add(mealDiaryDto);
            }

            return mealDiaryDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 기록 목록을 조회할 수 없습니다."
            );
        }
    }

    // 회원 번호를 받아 오늘 날짜의 식단 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<MealDiaryDto> findTodayMealDiariesByMemberId(Long memberId) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberId)) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }

        try {
            LocalDate today = LocalDate.now();
            List<MealDiary> mealDiaries =
                    mealDiaryRepository.findByMemberIdAndMealDateOrderByMealTimeAsc(memberId, today);
            List<MealDiaryDto> mealDiaryDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (MealDiary mealDiary : mealDiaries) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MealDiaryDto mealDiaryDto = new MealDiaryDto();
                mealDiaryDto.setMealDiaryId(mealDiary.getMealDiaryId());
                mealDiaryDto.setMemberId(mealDiary.getMemberId());
                mealDiaryDto.setMealDate(mealDiary.getMealDate());
                mealDiaryDto.setMealType(mealDiary.getMealType());
                mealDiaryDto.setMealTime(mealDiary.getMealTime());
                mealDiaryDto.setMemo(mealDiary.getMemo());
                mealDiaryDto.setCreatedAt(mealDiary.getCreatedAt());
                mealDiaryDto.setUpdatedAt(mealDiary.getUpdatedAt());
                mealDiaryDtos.add(mealDiaryDto);
            }

            return mealDiaryDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "오늘의 식단 기록을 조회할 수 없습니다.");
        }
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 식단 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<MealDiaryDto> findMealsByMember(Long memberId, LocalDate mealDate) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberId)) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }

        try {
            List<MealDiary> mealDiaries =
                    mealDate == null
                            ? mealDiaryRepository.findByMemberIdOrderByMealDateAscMealTimeAsc(memberId)
                            : mealDiaryRepository.findByMemberIdAndMealDateOrderByMealTimeAsc(memberId, mealDate);
            List<MealDiaryDto> mealDiaryDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (MealDiary mealDiary : mealDiaries) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MealDiaryDto mealDiaryDto = new MealDiaryDto();
                mealDiaryDto.setMealDiaryId(mealDiary.getMealDiaryId());
                mealDiaryDto.setMemberId(mealDiary.getMemberId());
                mealDiaryDto.setMealDate(mealDiary.getMealDate());
                mealDiaryDto.setMealType(mealDiary.getMealType());
                mealDiaryDto.setMealTime(mealDiary.getMealTime());
                mealDiaryDto.setMemo(mealDiary.getMemo());
                mealDiaryDto.setCreatedAt(mealDiary.getCreatedAt());
                mealDiaryDto.setUpdatedAt(mealDiary.getUpdatedAt());
                mealDiaryDtos.add(mealDiaryDto);
            }

            return mealDiaryDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "식단 기록을 조회할 수 없습니다.");
        }
    }

    // 식단 기록 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public MealDiaryDto findMealDiaryById(Long mealDiaryId) {
        if (mealDiaryId == null || mealDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            MealDiary mealDiary = mealDiaryRepository.findById(mealDiaryId).orElse(null);
            if (mealDiary == null) {
                throw new ResponseStatusException(NOT_FOUND, "식단 기록을 찾을 수 없습니다. meal_diary_id=" + mealDiaryId);
            }
            // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
            requireOwner(mealDiary.getMemberId());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MealDiaryDto mealDiaryDto = new MealDiaryDto();
            mealDiaryDto.setMealDiaryId(mealDiary.getMealDiaryId());
            mealDiaryDto.setMemberId(mealDiary.getMemberId());
            mealDiaryDto.setMealDate(mealDiary.getMealDate());
            mealDiaryDto.setMealType(mealDiary.getMealType());
            mealDiaryDto.setMealTime(mealDiary.getMealTime());
            mealDiaryDto.setMemo(mealDiary.getMemo());
            mealDiaryDto.setCreatedAt(mealDiary.getCreatedAt());
            mealDiaryDto.setUpdatedAt(mealDiary.getUpdatedAt());
            return mealDiaryDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 기록 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 식단 기록을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public MealDiaryDto insertMealDiary(MealDiaryDto mealDiaryDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (mealDiaryDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "식단 기록 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        mealDiaryDto.setMemberId(requestedMember(mealDiaryDto.getMemberId()));
        if (mealDiaryDto.getMemberId() == null || mealDiaryDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (mealDiaryDto.getMealDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_date는 필수입니다.");
        }
        if (mealDiaryDto.getMealType() == null
                || !MEAL_TYPES.contains(mealDiaryDto.getMealType().trim().toUpperCase())) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "meal_type은 BREAKFAST, LUNCH, DINNER, SNACK 중 하나여야 합니다."
            );
        }
        if (mealDiaryDto.getMemo() != null
                && mealDiaryDto.getMemo().trim().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 500자 이하여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(mealDiaryDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + mealDiaryDto.getMemberId());
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        MealDiary mealDiary = new MealDiary();
        mealDiary.setMemberId(mealDiaryDto.getMemberId());
        mealDiary.setMealDate(mealDiaryDto.getMealDate());
        mealDiary.setMealType(mealDiaryDto.getMealType().trim().toUpperCase());
        mealDiary.setMealTime(mealDiaryDto.getMealTime());
        mealDiary.setMemo(trimToNull(mealDiaryDto.getMemo()));
        mealDiary.setCreatedAt(now);
        mealDiary.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            MealDiary savedMealDiary = mealDiaryRepository.save(mealDiary);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            mealDiaryRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MealDiaryDto savedMealDiaryDto = new MealDiaryDto();
            savedMealDiaryDto.setMealDiaryId(savedMealDiary.getMealDiaryId());
            savedMealDiaryDto.setMemberId(savedMealDiary.getMemberId());
            savedMealDiaryDto.setMealDate(savedMealDiary.getMealDate());
            savedMealDiaryDto.setMealType(savedMealDiary.getMealType());
            savedMealDiaryDto.setMealTime(savedMealDiary.getMealTime());
            savedMealDiaryDto.setMemo(savedMealDiary.getMemo());
            savedMealDiaryDto.setCreatedAt(savedMealDiary.getCreatedAt());
            savedMealDiaryDto.setUpdatedAt(savedMealDiary.getUpdatedAt());
            return savedMealDiaryDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "식단 기록을 등록할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 기록을 등록할 수 없습니다."
            );
        }
    }

    // 기존 식단 기록을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public MealDiaryDto updateMealDiary(Long mealDiaryId, MealDiaryDto mealDiaryDto) {
        if (mealDiaryId == null || mealDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        MealDiary mealDiary = mealDiaryRepository.findById(mealDiaryId).orElse(null);
        if (mealDiary == null) {
            throw new ResponseStatusException(NOT_FOUND, "식단 기록을 찾을 수 없습니다. meal_diary_id=" + mealDiaryId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(mealDiary.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (mealDiaryDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "식단 기록 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        mealDiaryDto.setMemberId(requestedMember(mealDiaryDto.getMemberId()));
        if (mealDiaryDto.getMemberId() == null || mealDiaryDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (mealDiaryDto.getMealDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_date는 필수입니다.");
        }
        if (mealDiaryDto.getMealType() == null
                || !MEAL_TYPES.contains(mealDiaryDto.getMealType().trim().toUpperCase())) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "meal_type은 BREAKFAST, LUNCH, DINNER, SNACK 중 하나여야 합니다."
            );
        }
        if (mealDiaryDto.getMemo() != null
                && mealDiaryDto.getMemo().trim().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 500자 이하여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(mealDiaryDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + mealDiaryDto.getMemberId());
        }

        mealDiary.setMemberId(mealDiaryDto.getMemberId());
        mealDiary.setMealDate(mealDiaryDto.getMealDate());
        mealDiary.setMealType(mealDiaryDto.getMealType().trim().toUpperCase());
        mealDiary.setMealTime(mealDiaryDto.getMealTime());
        mealDiary.setMemo(trimToNull(mealDiaryDto.getMemo()));
        mealDiary.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            MealDiary savedMealDiary = mealDiaryRepository.save(mealDiary);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            mealDiaryRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MealDiaryDto savedMealDiaryDto = new MealDiaryDto();
            savedMealDiaryDto.setMealDiaryId(savedMealDiary.getMealDiaryId());
            savedMealDiaryDto.setMemberId(savedMealDiary.getMemberId());
            savedMealDiaryDto.setMealDate(savedMealDiary.getMealDate());
            savedMealDiaryDto.setMealType(savedMealDiary.getMealType());
            savedMealDiaryDto.setMealTime(savedMealDiary.getMealTime());
            savedMealDiaryDto.setMemo(savedMealDiary.getMemo());
            savedMealDiaryDto.setCreatedAt(savedMealDiary.getCreatedAt());
            savedMealDiaryDto.setUpdatedAt(savedMealDiary.getUpdatedAt());
            return savedMealDiaryDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "식단 기록을 수정할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 기록을 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 식단 기록의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteMealDiary(Long mealDiaryId) {
        if (mealDiaryId == null || mealDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_id는 양수여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!mealDiaryRepository.existsById(mealDiaryId)) {
            throw new ResponseStatusException(NOT_FOUND, "식단 기록을 찾을 수 없습니다. meal_diary_id=" + mealDiaryId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(mealDiaryRepository.findById(mealDiaryId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.")).getMemberId());

        try {
            for (MealDiaryFood mealDiaryFood : mealDiaryFoodRepository.findAll()) {
                if (mealDiaryId.equals(mealDiaryFood.getMealDiaryId())) {
                    // 해당 삭제 메서드를 호출합니다. 상위 기록은 관련 하위 기록 처리 후 삭제됩니다.
                    mealDiaryFoodRepository.deleteById(mealDiaryFood.getMealDiaryFoodId());
                }
            }
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            mealDiaryFoodRepository.flush();
            mealDiaryRepository.deleteById(mealDiaryId);
            mealDiaryRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "식단 기록의 연관 데이터를 삭제할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 기록을 삭제할 수 없습니다."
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
}
