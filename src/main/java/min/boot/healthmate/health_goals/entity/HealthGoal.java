package min.boot.healthmate.health_goals.entity;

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

// 건강 목표 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "health_goals")
@Getter
@Setter
@NoArgsConstructor
public class HealthGoal {

    // 건강 목표 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Long goalId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 목표 종류(WEIGHT, CALORIE, PROTEIN, EXERCISE)
    @Column(name = "goal_type")
    private String goalType;

    // 달성하려는 목표 수치
    @Column(name = "target_value")
    private BigDecimal targetValue;

    // 목표 수치의 단위
    @Column(name = "target_unit")
    private String targetUnit;

    // 목표 시작 당시 수치
    @Column(name = "start_value")
    private BigDecimal startValue;

    // 목표 시작일
    @Column(name = "start_date")
    private LocalDate startDate;

    // 목표 종료일
    @Column(name = "end_date")
    private LocalDate endDate;

    // 목표 상태(ACTIVE, ACHIEVED, STOPPED)
    @Column(name = "goal_status")
    private String goalStatus;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

