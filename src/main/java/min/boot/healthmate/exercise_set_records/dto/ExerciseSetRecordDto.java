package min.boot.healthmate.exercise_set_records.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 운동 세트 기록의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class ExerciseSetRecordDto {

    // 운동 세트 기록 번호
    @JsonProperty("exercise_set_record_id")
    private Long exerciseSetRecordId;

    // 운동 기록 번호
    @JsonProperty("exercise_diary_id")
    private Long exerciseDiaryId;

    // 운동 세트 순서
    @JsonProperty("set_number")
    private Integer setNumber;

    // 한 세트에서 반복한 횟수
    @JsonProperty("repetitions")
    private Integer repetitions;

    // 실제 운동 중량(kg)
    @JsonProperty("weight_kg")
    private BigDecimal weightKg;

    // 세트 후 휴식 시간(초)
    @JsonProperty("rest_seconds")
    private Integer restSeconds;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

