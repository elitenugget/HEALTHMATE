package min.boot.healthmate.water_intakes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// 수분 섭취 기록 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "water_intakes")
@Getter
@Setter
@NoArgsConstructor
public class WaterIntake {

    // 수분 섭취 기록 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "water_intake_id")
    private Long waterIntakeId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 물을 마신 날짜와 시각
    @Column(name = "intake_at")
    private LocalDateTime intakeAt;

    // 수분 섭취량(mL)
    @Column(name = "intake_ml")
    private Long intakeMl;

    // 사용자가 작성한 메모
    @Column(name = "memo")
    private String memo;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

