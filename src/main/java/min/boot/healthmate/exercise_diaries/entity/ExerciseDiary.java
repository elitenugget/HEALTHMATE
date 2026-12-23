package min.boot.healthmate.exercise_diaries.entity;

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

// 운동 기록 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "exercise_diaries")
@Getter
@Setter
@NoArgsConstructor
public class ExerciseDiary {

    // 운동 기록 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exercise_diary_id")
    private Long exerciseDiaryId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 운동 종류 번호
    @Column(name = "exercise_id")
    private Long exerciseId;

    // 운동한 날짜
    @Column(name = "exercise_date")
    private LocalDate exerciseDate;

    // 운동 시작 시각
    @Column(name = "start_time")
    private LocalDateTime startTime;

    // 실제로 운동한 시간(분)
    @Column(name = "duration_min")
    private Integer durationMin;

    // 운동으로 소모한 열량(kcal)
    @Column(name = "burned_calories_kcal")
    private BigDecimal burnedCaloriesKcal;

    // 운동 강도(LOW, MODERATE, HIGH)
    @Column(name = "intensity")
    private String intensity;

    // 사용자가 작성한 메모
    @Column(name = "memo")
    private String memo;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

