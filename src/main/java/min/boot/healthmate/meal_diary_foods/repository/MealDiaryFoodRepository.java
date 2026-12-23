package min.boot.healthmate.meal_diary_foods.repository;

import min.boot.healthmate.meal_diary_foods.entity.MealDiaryFood;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 식단의 섭취 음식의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface MealDiaryFoodRepository extends JpaRepository<MealDiaryFood, Long> {
    // 식단 기록 번호에 속한 음식을 기록 번호 오름차순으로 조회합니다.
    List<MealDiaryFood> findByMealDiaryIdOrderByMealDiaryFoodIdAsc(Long mealDiaryId);
    // 허용된 상위 기록 번호 목록에 포함되는 식단의 섭취 음식만 조회합니다.
    List<MealDiaryFood> findByMealDiaryIdIn(List<Long> diaryIds);
}

