package min.boot.healthmate.exercises.repository;

import min.boot.healthmate.exercises.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// 운동 종류의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    // 공개 항목과 본인이 등록한 항목을 페이지 단위로 조회합니다.
    Page<Exercise> findByIsPublicTrueOrCreatedByMemberId(Long memberId, Pageable pageable);

    // 이름의 부분 일치(대소문자 무시)와 공개 또는 본인 조건을 함께 적용하여 페이지로 반환합니다.
    Page<Exercise> findByExerciseNameContainingIgnoreCaseAndIsPublicTrueOrExerciseNameContainingIgnoreCaseAndCreatedByMemberId(
            String publicKeyword, String ownKeyword, Long memberId, Pageable pageable
    );
}

