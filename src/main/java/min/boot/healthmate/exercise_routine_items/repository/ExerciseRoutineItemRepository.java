package min.boot.healthmate.exercise_routine_items.repository;

import min.boot.healthmate.exercise_routine_items.entity.ExerciseRoutineItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 루틴 구성 운동의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface ExerciseRoutineItemRepository extends JpaRepository<ExerciseRoutineItem, Long> {
    // 상위 번호에 속한 루틴 구성 운동을 표시 순서 오름차순으로 조회합니다.
    List<ExerciseRoutineItem> findByRoutineIdOrderByDisplayOrderAsc(Long routineId);

    // 상위 번호에 속한 루틴 구성 운동을(를) 삭제하는 Query Method입니다.
    void deleteByRoutineId(Long routineId);
    // 상위 번호와 순서 조건으로 중복 존재 여부를 검사합니다.
    boolean existsByRoutineIdAndDisplayOrder(Long routineId, Integer displayOrder);
    // 상위 번호와 순서 조건으로 중복 존재 여부를 검사합니다. 수정할 현재 항목은 중복 검색에서 제외합니다.
    boolean existsByRoutineIdAndDisplayOrderAndRoutineItemIdNot(
            Long routineId,
            Integer displayOrder,
            Long routineItemId
    );
    // 허용된 상위 기록 번호 목록에 포함되는 루틴 구성 운동만 조회합니다.
    List<ExerciseRoutineItem> findByRoutineIdIn(List<Long> routineIds);
}

