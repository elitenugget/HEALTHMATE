package min.boot.healthmate.exercise_routine_items.entity;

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

// 루틴 구성 운동 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "exercise_routine_items")
@Getter
@Setter
@NoArgsConstructor
public class ExerciseRoutineItem {

    // 루틴 구성 운동 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "routine_item_id")
    private Long routineItemId;

    // 운동 루틴 번호
    @Column(name = "routine_id")
    private Long routineId;

    // 운동 종류 번호
    @Column(name = "exercise_id")
    private Long exerciseId;

    // 목록에 표시할 순서
    @Column(name = "display_order")
    private Integer displayOrder;

    // 목표 세트 수
    @Column(name = "target_sets")
    private Integer targetSets;

    // 목표 반복 횟수
    @Column(name = "target_repetitions")
    private Integer targetRepetitions;

    // 목표 운동 시간(분)
    @Column(name = "target_duration_min")
    private Integer targetDurationMin;

    // 목표 운동 중량(kg)
    @Column(name = "target_weight_kg")
    private BigDecimal targetWeightKg;
}

