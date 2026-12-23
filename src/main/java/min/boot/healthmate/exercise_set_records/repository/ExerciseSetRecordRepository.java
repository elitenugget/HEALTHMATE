package min.boot.healthmate.exercise_set_records.repository;

import min.boot.healthmate.exercise_set_records.entity.ExerciseSetRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 운동 세트 기록의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface ExerciseSetRecordRepository extends JpaRepository<ExerciseSetRecord, Long> {
    // 운동 기록 번호에 속한 세트를 세트 번호 오름차순으로 조회합니다.
    List<ExerciseSetRecord> findByExerciseDiaryIdOrderBySetNumberAsc(Long exerciseDiaryId);

    // 상위 번호에 속한 운동 세트 기록을(를) 삭제하는 Query Method입니다.
    void deleteByExerciseDiaryId(Long exerciseDiaryId);

    // 상위 번호와 순서 조건으로 중복 존재 여부를 검사합니다.
    boolean existsByExerciseDiaryIdAndSetNumber(Long exerciseDiaryId, Integer setNumber);

    // 상위 번호와 순서 조건으로 중복 존재 여부를 검사합니다. 수정할 현재 항목은 중복 검색에서 제외합니다.
    boolean existsByExerciseDiaryIdAndSetNumberAndExerciseSetRecordIdNot(
            Long exerciseDiaryId,
            Integer setNumber,
            Long exerciseSetRecordId
    );
    // 허용된 상위 기록 번호 목록에 포함되는 운동 세트 기록만 조회합니다.
    List<ExerciseSetRecord> findByExerciseDiaryIdIn(List<Long> diaryIds);
}

