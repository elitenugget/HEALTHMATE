package min.boot.healthmate.meal_diary_foods.service;

import min.boot.healthmate.foods.entity.Food;
import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.meal_diary_foods.dto.MealDiaryFoodDto;
import min.boot.healthmate.meal_diary_foods.entity.MealDiaryFood;
import min.boot.healthmate.meal_diary_foods.repository.MealDiaryFoodRepository;
import min.boot.healthmate.meal_diaries.repository.MealDiaryRepository;
import min.boot.healthmate.meal_diaries.entity.MealDiary;
import min.boot.healthmate.foods.repository.FoodRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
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

// 식단의 섭취 음식의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class MealDiaryFoodService {

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 식단의 섭취 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MealDiaryFoodRepository mealDiaryFoodRepository;
    // 식단의 섭취 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MealDiaryRepository mealDiaryRepository;
    // 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final FoodRepository foodRepository;

    // 현재 회원이 조회할 수 있는 식단의 섭취 음식 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<MealDiaryFoodDto> findAllMealDiaryFoods() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<MealDiaryFood> mealDiaryFoods = mealDiaryFoodRepository.findByMealDiaryIdIn(mealDiaryIds());
            List<MealDiaryFoodDto> mealDiaryFoodDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (MealDiaryFood mealDiaryFood : mealDiaryFoods) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MealDiaryFoodDto mealDiaryFoodDto = new MealDiaryFoodDto();
                mealDiaryFoodDto.setMealDiaryFoodId(mealDiaryFood.getMealDiaryFoodId());
                mealDiaryFoodDto.setMealDiaryId(mealDiaryFood.getMealDiaryId());
                mealDiaryFoodDto.setFoodId(mealDiaryFood.getFoodId());
                mealDiaryFoodDto.setServingG(mealDiaryFood.getServingG());
                mealDiaryFoodDto.setCaloriesKcal(mealDiaryFood.getCaloriesKcal());
                mealDiaryFoodDto.setCarbohydrateG(mealDiaryFood.getCarbohydrateG());
                mealDiaryFoodDto.setProteinG(mealDiaryFood.getProteinG());
                mealDiaryFoodDto.setFatG(mealDiaryFood.getFatG());
                mealDiaryFoodDto.setCreatedAt(mealDiaryFood.getCreatedAt());
                mealDiaryFoodDtos.add(mealDiaryFoodDto);
            }

            return mealDiaryFoodDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 음식 목록을 조회할 수 없습니다."
            );
        }
    }

    // 상위 기록 번호에 속한 식단의 섭취 음식을 조회합니다.
    @Transactional(readOnly = true)
    public List<MealDiaryFoodDto> findFoodsByDiary(Long mealDiaryId, Long memberId) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (mealDiaryId == null || mealDiaryId <= 0 || memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "식단 기록 번호와 회원 번호는 양수여야 합니다.");
        }
        requireMealDiary(mealDiaryId);

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            MealDiary diary = mealDiaryRepository.findById(mealDiaryId).orElse(null);
            if (diary == null || !memberId.equals(diary.getMemberId())) {
                throw new ResponseStatusException(NOT_FOUND, "식단 기록을 찾을 수 없습니다.");
            }
            List<MealDiaryFood> mealDiaryFoods = mealDiaryFoodRepository.findByMealDiaryIdOrderByMealDiaryFoodIdAsc(mealDiaryId);
            List<MealDiaryFoodDto> mealDiaryFoodDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (MealDiaryFood mealDiaryFood : mealDiaryFoods) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                MealDiaryFoodDto mealDiaryFoodDto = new MealDiaryFoodDto();
                mealDiaryFoodDto.setMealDiaryFoodId(mealDiaryFood.getMealDiaryFoodId());
                mealDiaryFoodDto.setMealDiaryId(mealDiaryFood.getMealDiaryId());
                mealDiaryFoodDto.setFoodId(mealDiaryFood.getFoodId());
                mealDiaryFoodDto.setServingG(mealDiaryFood.getServingG());
                mealDiaryFoodDto.setCaloriesKcal(mealDiaryFood.getCaloriesKcal());
                mealDiaryFoodDto.setCarbohydrateG(mealDiaryFood.getCarbohydrateG());
                mealDiaryFoodDto.setProteinG(mealDiaryFood.getProteinG());
                mealDiaryFoodDto.setFatG(mealDiaryFood.getFatG());
                mealDiaryFoodDto.setCreatedAt(mealDiaryFood.getCreatedAt());
                mealDiaryFoodDtos.add(mealDiaryFoodDto);
            }

            return mealDiaryFoodDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 음식 목록을 조회할 수 없습니다."
            );
        }
    }

    // 식단의 섭취 음식 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public MealDiaryFoodDto findMealDiaryFoodById(Long mealDiaryFoodId) {
        if (mealDiaryFoodId == null || mealDiaryFoodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_food_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            MealDiaryFood mealDiaryFood = mealDiaryFoodRepository.findById(mealDiaryFoodId).orElse(null);
            if (mealDiaryFood == null) {
                throw new ResponseStatusException(NOT_FOUND, "식단 음식을 찾을 수 없습니다. meal_diary_food_id=" + mealDiaryFoodId);
            }
            requireMealDiary(mealDiaryFood.getMealDiaryId());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MealDiaryFoodDto mealDiaryFoodDto = new MealDiaryFoodDto();
            mealDiaryFoodDto.setMealDiaryFoodId(mealDiaryFood.getMealDiaryFoodId());
            mealDiaryFoodDto.setMealDiaryId(mealDiaryFood.getMealDiaryId());
            mealDiaryFoodDto.setFoodId(mealDiaryFood.getFoodId());
            mealDiaryFoodDto.setServingG(mealDiaryFood.getServingG());
            mealDiaryFoodDto.setCaloriesKcal(mealDiaryFood.getCaloriesKcal());
            mealDiaryFoodDto.setCarbohydrateG(mealDiaryFood.getCarbohydrateG());
            mealDiaryFoodDto.setProteinG(mealDiaryFood.getProteinG());
            mealDiaryFoodDto.setFatG(mealDiaryFood.getFatG());
            mealDiaryFoodDto.setCreatedAt(mealDiaryFood.getCreatedAt());
            return mealDiaryFoodDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "식단 음식 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 식단의 섭취 음식을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public MealDiaryFoodDto insertMealDiaryFood(MealDiaryFoodDto mealDiaryFoodDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (mealDiaryFoodDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "식단 음식 정보가 필요합니다.");
        }
        if (mealDiaryFoodDto.getMealDiaryId() == null || mealDiaryFoodDto.getMealDiaryId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_id는 양수여야 합니다.");
        }
        if (mealDiaryFoodDto.getFoodId() == null || mealDiaryFoodDto.getFoodId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        if (mealDiaryFoodDto.getServingG() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_g" + "는 필수입니다.");
        }
        if (mealDiaryFoodDto.getServingG().scale() > 2 || mealDiaryFoodDto.getServingG().precision() - mealDiaryFoodDto.getServingG().scale() > 6) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_g" + "는 NUMBER(8,2) 범위여야 합니다.");
        }
        if (mealDiaryFoodDto.getServingG().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_g" + "는 0보다 커야 합니다.");
        }

        requireMealDiary(mealDiaryFoodDto.getMealDiaryId());
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!mealDiaryRepository.existsById(mealDiaryFoodDto.getMealDiaryId())) {
            throw new ResponseStatusException(NOT_FOUND, "식사일기를 찾을 수 없습니다.");
        }
        validateNutritionInputs(mealDiaryFoodDto);

        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        MealDiaryFood mealDiaryFood = new MealDiaryFood();
        mealDiaryFood.setMealDiaryId(mealDiaryFoodDto.getMealDiaryId());
        mealDiaryFood.setFoodId(mealDiaryFoodDto.getFoodId());
        mealDiaryFood.setServingG(mealDiaryFoodDto.getServingG());
        mealDiaryFood.setCaloriesKcal(mealDiaryFoodDto.getCaloriesKcal());
        mealDiaryFood.setCarbohydrateG(mealDiaryFoodDto.getCarbohydrateG());
        mealDiaryFood.setProteinG(mealDiaryFoodDto.getProteinG());
        mealDiaryFood.setFatG(mealDiaryFoodDto.getFatG());
        mealDiaryFood.setCreatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            MealDiaryFood savedMealDiaryFood = mealDiaryFoodRepository.save(mealDiaryFood);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            mealDiaryFoodRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MealDiaryFoodDto savedMealDiaryFoodDto = new MealDiaryFoodDto();
            savedMealDiaryFoodDto.setMealDiaryFoodId(savedMealDiaryFood.getMealDiaryFoodId());
            savedMealDiaryFoodDto.setMealDiaryId(savedMealDiaryFood.getMealDiaryId());
            savedMealDiaryFoodDto.setFoodId(savedMealDiaryFood.getFoodId());
            savedMealDiaryFoodDto.setServingG(savedMealDiaryFood.getServingG());
            savedMealDiaryFoodDto.setCaloriesKcal(savedMealDiaryFood.getCaloriesKcal());
            savedMealDiaryFoodDto.setCarbohydrateG(savedMealDiaryFood.getCarbohydrateG());
            savedMealDiaryFoodDto.setProteinG(savedMealDiaryFood.getProteinG());
            savedMealDiaryFoodDto.setFatG(savedMealDiaryFood.getFatG());
            savedMealDiaryFoodDto.setCreatedAt(savedMealDiaryFood.getCreatedAt());
            return savedMealDiaryFoodDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "식단 음식의 제약조건을 확인해 주세요.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "식단 음식을 등록할 수 없습니다.");
        }
    }

    // 기존 식단의 섭취 음식을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public MealDiaryFoodDto updateMealDiaryFood(
            Long mealDiaryFoodId,
            MealDiaryFoodDto mealDiaryFoodDto
    ) {
        if (mealDiaryFoodId == null || mealDiaryFoodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_food_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        MealDiaryFood mealDiaryFood = mealDiaryFoodRepository.findById(mealDiaryFoodId).orElse(null);
        if (mealDiaryFood == null) {
            throw new ResponseStatusException(NOT_FOUND, "식단 음식을 찾을 수 없습니다. meal_diary_food_id=" + mealDiaryFoodId);
        }
        requireMealDiary(mealDiaryFood.getMealDiaryId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (mealDiaryFoodDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "식단 음식 정보가 필요합니다.");
        }
        if (mealDiaryFoodDto.getMealDiaryId() == null || mealDiaryFoodDto.getMealDiaryId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_id는 양수여야 합니다.");
        }
        if (mealDiaryFoodDto.getFoodId() == null || mealDiaryFoodDto.getFoodId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        if (mealDiaryFoodDto.getServingG() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_g" + "는 필수입니다.");
        }
        if (mealDiaryFoodDto.getServingG().scale() > 2 || mealDiaryFoodDto.getServingG().precision() - mealDiaryFoodDto.getServingG().scale() > 6) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_g" + "는 NUMBER(8,2) 범위여야 합니다.");
        }
        if (mealDiaryFoodDto.getServingG().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "serving_g" + "는 0보다 커야 합니다.");
        }

        requireMealDiary(mealDiaryFoodDto.getMealDiaryId());
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!mealDiaryRepository.existsById(mealDiaryFoodDto.getMealDiaryId())) {
            throw new ResponseStatusException(NOT_FOUND, "식사일기를 찾을 수 없습니다.");
        }
        validateNutritionInputs(mealDiaryFoodDto);

        mealDiaryFood.setMealDiaryId(mealDiaryFoodDto.getMealDiaryId());
        mealDiaryFood.setFoodId(mealDiaryFoodDto.getFoodId());
        mealDiaryFood.setServingG(mealDiaryFoodDto.getServingG());
        mealDiaryFood.setCaloriesKcal(mealDiaryFoodDto.getCaloriesKcal());
        mealDiaryFood.setCarbohydrateG(mealDiaryFoodDto.getCarbohydrateG());
        mealDiaryFood.setProteinG(mealDiaryFoodDto.getProteinG());
        mealDiaryFood.setFatG(mealDiaryFoodDto.getFatG());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            MealDiaryFood savedMealDiaryFood = mealDiaryFoodRepository.save(mealDiaryFood);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            mealDiaryFoodRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            MealDiaryFoodDto savedMealDiaryFoodDto = new MealDiaryFoodDto();
            savedMealDiaryFoodDto.setMealDiaryFoodId(savedMealDiaryFood.getMealDiaryFoodId());
            savedMealDiaryFoodDto.setMealDiaryId(savedMealDiaryFood.getMealDiaryId());
            savedMealDiaryFoodDto.setFoodId(savedMealDiaryFood.getFoodId());
            savedMealDiaryFoodDto.setServingG(savedMealDiaryFood.getServingG());
            savedMealDiaryFoodDto.setCaloriesKcal(savedMealDiaryFood.getCaloriesKcal());
            savedMealDiaryFoodDto.setCarbohydrateG(savedMealDiaryFood.getCarbohydrateG());
            savedMealDiaryFoodDto.setProteinG(savedMealDiaryFood.getProteinG());
            savedMealDiaryFoodDto.setFatG(savedMealDiaryFood.getFatG());
            savedMealDiaryFoodDto.setCreatedAt(savedMealDiaryFood.getCreatedAt());
            return savedMealDiaryFoodDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "식단 음식의 제약조건을 확인해 주세요.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "식단 음식을 수정할 수 없습니다.");
        }
    }

    // 직접 입력한 열량과 탄수화물·단백질·지방 수치의 필수값과 범위를 확인합니다.
    private void validateNutritionInputs(MealDiaryFoodDto dto) {
        requireFood(dto.getFoodId());
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!foodRepository.existsById(dto.getFoodId())) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다.");
        }
        validateNutrient(dto.getCaloriesKcal(), "calories_kcal");
        validateNutrient(dto.getCarbohydrateG(), "carbohydrate_g");
        validateNutrient(dto.getProteinG(), "protein_g");
        validateNutrient(dto.getFatG(), "fat_g");
    }

    // 개별 영양값이 허용되는 숫자 범위와 소수점 자릿수인지 확인합니다.
    private void validateNutrient(BigDecimal value, String field) {
        if (value == null) {
            throw new ResponseStatusException(BAD_REQUEST, field + "는 필수입니다.");
        }
        if (value.signum() < 0 || value.scale() > 2 || value.precision() - value.scale() > 6) {
            throw new ResponseStatusException(BAD_REQUEST, field + "는 0 이상의 NUMBER(8,2) 범위여야 합니다.");
        }
    }

    // 삭제할 식단의 섭취 음식의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteMealDiaryFood(Long mealDiaryFoodId) {
        if (mealDiaryFoodId == null || mealDiaryFoodId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "meal_diary_food_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!mealDiaryFoodRepository.existsById(mealDiaryFoodId)) {
            throw new ResponseStatusException(NOT_FOUND, "식단 음식을 찾을 수 없습니다. meal_diary_food_id=" + mealDiaryFoodId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        MealDiaryFood mealDiaryFood = mealDiaryFoodRepository.findById(mealDiaryFoodId).orElse(null);
        if (mealDiaryFood == null) {
            throw new ResponseStatusException(NOT_FOUND, "식단 음식을 찾을 수 없습니다. meal_diary_food_id=" + mealDiaryFoodId);
        }
        requireMealDiary(mealDiaryFood.getMealDiaryId());

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            mealDiaryFoodRepository.deleteById(mealDiaryFoodId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            mealDiaryFoodRepository.flush();
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "식단 음식을 삭제할 수 없습니다.");
        }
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

    // 상위 식단 기록이 존재하며 본인 소유인지 확인합니다.
    private void requireMealDiary(Long diaryId) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        MealDiary diary = mealDiaryRepository.findById(diaryId).orElse(null);
        if (diary == null) {
            throw new ResponseStatusException(NOT_FOUND, "식단 기록을 찾을 수 없습니다.");
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(diary.getMemberId());
    }

    // 로그인 회원의 식단 기록 번호 목록을 만듭니다.
    private List<Long> mealDiaryIds() {
        List<Long> ids = new ArrayList<>();
        for (MealDiary diary : mealDiaryRepository.findByMemberIdOrderByMealDateAscMealTimeAsc(userDetailsService.memberId())) {
            ids.add(diary.getMealDiaryId());
        }
        return ids;
    }
}
