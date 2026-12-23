package min.boot.healthmate.water_intakes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// 수분 섭취 기록의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class WaterIntakeDto {

    // 수분 섭취 기록 번호
    @JsonProperty("water_intake_id")
    private Long waterIntakeId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 물을 마신 날짜와 시각
    @JsonProperty("intake_at")
    private LocalDateTime intakeAt;

    // 수분 섭취량(mL)
    @JsonProperty("intake_ml")
    private Long intakeMl;

    // 사용자가 작성한 메모
    @JsonProperty("memo")
    private String memo;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

