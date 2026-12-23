package min.boot.healthmate.exercise_diaries.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// 운동 기록의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class ExerciseDiaryDto {

    // 운동 기록 번호
    @JsonProperty("exercise_diary_id")
    private Long exerciseDiaryId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 운동 종류 번호
    @JsonProperty("exercise_id")
    private Long exerciseId;

    // 운동한 날짜
    @JsonProperty("exercise_date")
    private LocalDate exerciseDate;

    // 운동 시작 시각
    @JsonProperty("start_time")
    private LocalDateTime startTime;

    // 실제로 운동한 시간(분)
    @JsonProperty("duration_min")
    private Integer durationMin;

    // 운동으로 소모한 열량(kcal)
    @JsonProperty("burned_calories_kcal")
    private BigDecimal burnedCaloriesKcal;

    // 운동 강도(LOW, MODERATE, HIGH)
    @JsonProperty("intensity")
    private String intensity;

    // 사용자가 작성한 메모
    @JsonProperty("memo")
    private String memo;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

