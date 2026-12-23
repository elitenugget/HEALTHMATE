package min.boot.healthmate.health_goals.repository;

import min.boot.healthmate.health_goals.entity.HealthGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 건강 목표의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface HealthGoalRepository extends JpaRepository<HealthGoal, Long> {
    // 회원 목표를 시작일과 목표 번호 내림차순으로 조회합니다.
    List<HealthGoal> findByMemberIdOrderByStartDateDescGoalIdDesc(Long memberId);

    // 회원 번호와 목표 상태로 조회하고 시작일·목표 번호의 내림차순으로 정렬합니다.
    List<HealthGoal> findByMemberIdAndGoalStatusOrderByStartDateDescGoalIdDesc(Long memberId, String goalStatus);
}

