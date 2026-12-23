package min.boot.healthmate.exercise_routines.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// 운동 루틴의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class ExerciseRoutineDto {

    // 운동 루틴 번호
    @JsonProperty("routine_id")
    private Long routineId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 루틴명
    @JsonProperty("routine_name")
    private String routineName;

    // 상세 설명
    @JsonProperty("description")
    private String description;

    // 다른 회원에게 공개할지 여부
    @JsonProperty("is_public")
    private Boolean isPublic;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

