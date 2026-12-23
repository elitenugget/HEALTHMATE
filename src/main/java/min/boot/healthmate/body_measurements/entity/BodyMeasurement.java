package min.boot.healthmate.body_measurements.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// 신체 측정 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "body_measurements")
@Getter
@Setter
@NoArgsConstructor
public class BodyMeasurement {

    // 신체 측정 기록 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "measurement_id")
    private Long measurementId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 신체 측정 날짜
    @Column(name = "measured_date")
    private LocalDate measuredDate;

    // 체중(kg)
    @Column(name = "weight_kg")
    private BigDecimal weightKg;

    // 체지방률(%)
    @Column(name = "body_fat_percent")
    private BigDecimal bodyFatPercent;

    // 골격근량(kg)
    @Column(name = "muscle_mass_kg")
    private BigDecimal muscleMassKg;

    // 사용자가 작성한 메모
    @Column(name = "memo")
    private String memo;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

