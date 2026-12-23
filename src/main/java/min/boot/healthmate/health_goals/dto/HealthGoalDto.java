package min.boot.healthmate.health_goals.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// 건강 목표의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class HealthGoalDto {

    // 건강 목표 번호
    @JsonProperty("goal_id")
    private Long goalId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 목표 종류(WEIGHT, CALORIE, PROTEIN, EXERCISE)
    @JsonProperty("goal_type")
    private String goalType;

    // 달성하려는 목표 수치
    @JsonProperty("target_value")
    private BigDecimal targetValue;

    // 목표 수치의 단위
    @JsonProperty("target_unit")
    private String targetUnit;

    // 목표 시작 당시 수치
    @JsonProperty("start_value")
    private BigDecimal startValue;

    // 목표 시작일
    @JsonProperty("start_date")
    private LocalDate startDate;

    // 목표 종료일
    @JsonProperty("end_date")
    private LocalDate endDate;

    // 목표 상태(ACTIVE, ACHIEVED, STOPPED)
    @JsonProperty("goal_status")
    private String goalStatus;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

