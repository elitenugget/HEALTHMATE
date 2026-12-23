package min.boot.healthmate.exercises.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 운동 종류의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class ExerciseDto {

    // 운동 종류 번호
    @JsonProperty("exercise_id")
    private Long exerciseId;

    // 운동명
    @JsonProperty("exercise_name")
    private String exerciseName;

    // 운동 분류(CARDIO, STRENGTH, FLEXIBILITY)
    @JsonProperty("exercise_category")
    private String exerciseCategory;

    // 운동의 MET 값
    @JsonProperty("met_value")
    private BigDecimal metValue;

    // 기본 운동 시간(분)
    @JsonProperty("default_duration_min")
    private Integer defaultDurationMin;

    // 상세 설명
    @JsonProperty("description")
    private String description;

    // 다른 회원에게 공개할지 여부
    @JsonProperty("is_public")
    private Boolean isPublic;

    // 항목을 등록한 회원의 번호
    @JsonProperty("created_by_member_id")
    private Long createdByMemberId;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

