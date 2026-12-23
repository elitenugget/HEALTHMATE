package min.boot.healthmate.exercise_routine_items.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// 루틴 구성 운동의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class ExerciseRoutineItemDto {

    // 루틴 구성 운동 번호
    @JsonProperty("routine_item_id")
    private Long routineItemId;

    // 운동 루틴 번호
    @JsonProperty("routine_id")
    private Long routineId;

    // 운동 종류 번호
    @JsonProperty("exercise_id")
    private Long exerciseId;

    // 목록에 표시할 순서
    @JsonProperty("display_order")
    private Integer displayOrder;

    // 목표 세트 수
    @JsonProperty("target_sets")
    private Integer targetSets;

    // 목표 반복 횟수
    @JsonProperty("target_repetitions")
    private Integer targetRepetitions;

    // 목표 운동 시간(분)
    @JsonProperty("target_duration_min")
    private Integer targetDurationMin;

    // 목표 운동 중량(kg)
    @JsonProperty("target_weight_kg")
    private BigDecimal targetWeightKg;
}

