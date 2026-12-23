package min.boot.healthmate.meal_diary_foods.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.meal_diary_foods.dto.MealDiaryFoodDto;
import min.boot.healthmate.meal_diary_foods.service.MealDiaryFoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 식단의 섭취 음식 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class MealDiaryFoodController {

    // 식단의 섭취 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MealDiaryFoodService mealDiaryFoodService;

    // 상위 기록 번호에 속한 식단의 섭취 음식을 조회합니다.
    @GetMapping("/api/meal-diary-foods/by-diary")
    public List<MealDiaryFoodDto> findFoodsByDiary(
            @RequestParam("member_id") Long memberId,
            @RequestParam("meal_diary_id") Long mealDiaryId
    ) {
        return mealDiaryFoodService.findFoodsByDiary(mealDiaryId, memberId);
    }

    // 식단의 섭취 음식 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/meal-diary-foods")
    public List<MealDiaryFoodDto> findAllMealDiaryFoods() {
        return mealDiaryFoodService.findAllMealDiaryFoods();
    }

    // 식단의 섭취 음식 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/meal-diary-foods/{mealDiaryFoodId}")
    public MealDiaryFoodDto findMealDiaryFoodById(@PathVariable Long mealDiaryFoodId) {
        return mealDiaryFoodService.findMealDiaryFoodById(mealDiaryFoodId);
    }

    // 식단의 섭취 음식 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/meal-diary-foods")
    public ResponseEntity<MealDiaryFoodDto> insertMealDiaryFood(
            @RequestBody MealDiaryFoodDto mealDiaryFoodDto
    ) {
        MealDiaryFoodDto savedMealDiaryFood = mealDiaryFoodService.insertMealDiaryFood(mealDiaryFoodDto);
        return new ResponseEntity<>(savedMealDiaryFood, HttpStatus.CREATED);
    }

    // 식단의 섭취 음식 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/meal-diary-foods/{mealDiaryFoodId}")
    public MealDiaryFoodDto updateMealDiaryFood(
            @PathVariable Long mealDiaryFoodId,
            @RequestBody MealDiaryFoodDto mealDiaryFoodDto
    ) {
        return mealDiaryFoodService.updateMealDiaryFood(mealDiaryFoodId, mealDiaryFoodDto);
    }

    // 식단의 섭취 음식 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/meal-diary-foods/{mealDiaryFoodId}")
    public ResponseEntity<Void> deleteMealDiaryFood(@PathVariable Long mealDiaryFoodId) {
        mealDiaryFoodService.deleteMealDiaryFood(mealDiaryFoodId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

