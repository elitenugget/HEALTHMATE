package min.boot.healthmate.water_intakes.repository;

import min.boot.healthmate.water_intakes.entity.WaterIntake;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

// 수분 섭취 기록의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface WaterIntakeRepository extends JpaRepository<WaterIntake, Long> {
    // 회원의 섭취 시각이 시작 시각 이상, 종료 시각 미만인 기록을 시간 오름차순으로 조회합니다.
    List<WaterIntake> findByMemberIdAndIntakeAtGreaterThanEqualAndIntakeAtLessThanOrderByIntakeAtAsc(
            Long memberId,
            LocalDateTime startAt,
            LocalDateTime endAt
    );
    // 전달된 회원 번호에 속하는 수분 섭취 기록의 목록을 조회합니다.
    List<WaterIntake> findByMemberId(Long memberId);
}

