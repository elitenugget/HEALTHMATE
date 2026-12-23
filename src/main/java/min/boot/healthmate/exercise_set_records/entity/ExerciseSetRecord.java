package min.boot.healthmate.exercise_set_records.entity;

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
import java.time.LocalDateTime;

// 운동 세트 기록 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "exercise_set_records")
@Getter
@Setter
@NoArgsConstructor
public class ExerciseSetRecord {

    // 운동 세트 기록 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exercise_set_record_id")
    private Long exerciseSetRecordId;

    // 운동 기록 번호
    @Column(name = "exercise_diary_id")
    private Long exerciseDiaryId;

    // 운동 세트 순서
    @Column(name = "set_number")
    private Integer setNumber;

    // 한 세트에서 반복한 횟수
    @Column(name = "repetitions")
    private Integer repetitions;

    // 실제 운동 중량(kg)
    @Column(name = "weight_kg")
    private BigDecimal weightKg;

    // 세트 후 휴식 시간(초)
    @Column(name = "rest_seconds")
    private Integer restSeconds;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

