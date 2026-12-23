package min.boot.healthmate.exercise_diaries.repository;

import min.boot.healthmate.exercise_diaries.entity.ExerciseDiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

// 운동 기록의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface ExerciseDiaryRepository extends JpaRepository<ExerciseDiary, Long> {
    // 회원의 운동을 날짜·시작 시각 오름차순으로 조회합니다.
    List<ExerciseDiary> findByMemberIdOrderByExerciseDateAscStartTimeAsc(Long memberId);

    // 회원과 지정된 운동 날짜를 조건으로 시작 시각 오름차순 조회합니다.
    List<ExerciseDiary> findByMemberIdAndExerciseDateOrderByStartTimeAsc(
            Long memberId,
            LocalDate exerciseDate
    );
}

