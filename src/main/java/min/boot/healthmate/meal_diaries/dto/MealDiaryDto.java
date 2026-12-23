package min.boot.healthmate.meal_diaries.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 식단 기록의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class MealDiaryDto {

    // 식단 기록 번호
    @JsonProperty("meal_diary_id")
    private Long mealDiaryId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 식사 날짜
    @JsonProperty("meal_date")
    private LocalDate mealDate;

    // 식사 구분(BREAKFAST, LUNCH, DINNER, SNACK)
    @JsonProperty("meal_type")
    private String mealType;

    // 식사 시각
    @JsonProperty("meal_time")
    private LocalDateTime mealTime;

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

