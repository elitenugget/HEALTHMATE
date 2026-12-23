package min.boot.healthmate.body_measurements.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// 신체 측정의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class BodyMeasurementDto {

    // 신체 측정 기록 번호
    @JsonProperty("measurement_id")
    private Long measurementId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 신체 측정 날짜
    @JsonProperty("measured_date")
    private LocalDate measuredDate;

    // 체중(kg)
    @JsonProperty("weight_kg")
    private BigDecimal weightKg;

    // 체지방률(%)
    @JsonProperty("body_fat_percent")
    private BigDecimal bodyFatPercent;

    // 골격근량(kg)
    @JsonProperty("muscle_mass_kg")
    private BigDecimal muscleMassKg;

    // 사용자가 작성한 메모
    @JsonProperty("memo")
    private String memo;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

