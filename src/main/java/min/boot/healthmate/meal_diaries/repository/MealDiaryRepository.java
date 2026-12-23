package min.boot.healthmate.meal_diaries.repository;

import min.boot.healthmate.meal_diaries.entity.MealDiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

// 식단 기록의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface MealDiaryRepository extends JpaRepository<MealDiary, Long> {
    // 회원의 식단을 식사 날짜·시각 오름차순으로 조회합니다.
    List<MealDiary> findByMemberIdOrderByMealDateAscMealTimeAsc(Long memberId);
    // 회원과 지정된 식사 날짜를 조건으로 식사 시각 오름차순 조회합니다.
    List<MealDiary> findByMemberIdAndMealDateOrderByMealTimeAsc(
            Long memberId,
            LocalDate mealDate
    );
}

