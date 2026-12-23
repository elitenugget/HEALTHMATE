package min.boot.healthmate.body_measurements.repository;

import min.boot.healthmate.body_measurements.entity.BodyMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// 신체 측정의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface BodyMeasurementRepository extends JpaRepository<BodyMeasurement, Long> {
    // 회원의 최신 기록 한 건을 반환합니다. 같은 날짜면 번호가 큰 기록이 우선입니다.
    Optional<BodyMeasurement> findFirstByMemberIdOrderByMeasuredDateDescMeasurementIdDesc(
            Long memberId
    );

    // 회원의 시작일~종료일 측정 기록을 날짜·번호 내림차순으로 조회합니다.
    List<BodyMeasurement> findByMemberIdAndMeasuredDateBetweenOrderByMeasuredDateDescMeasurementIdDesc(
            Long memberId, LocalDate startDate, LocalDate endDate
    );
    // 전달된 회원 번호에 속하는 신체 측정의 목록을 조회합니다.
    List<BodyMeasurement> findByMemberId(Long memberId);
}

