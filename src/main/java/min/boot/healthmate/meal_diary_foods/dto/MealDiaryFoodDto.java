package min.boot.healthmate.meal_diary_foods.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 식단의 섭취 음식의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class MealDiaryFoodDto {

    // 식단에 등록된 음식 기록 번호
    @JsonProperty("meal_diary_food_id")
    private Long mealDiaryFoodId;

    // 식단 기록 번호
    @JsonProperty("meal_diary_id")
    private Long mealDiaryId;

    // 음식 번호
    @JsonProperty("food_id")
    private Long foodId;

    // 실제 섭취량(g)
    @JsonProperty("serving_g")
    private BigDecimal servingG;

    // 열량(kcal)
    @JsonProperty("calories_kcal")
    private BigDecimal caloriesKcal;

    // 탄수화물(g)
    @JsonProperty("carbohydrate_g")
    private BigDecimal carbohydrateG;

    // 단백질(g)
    @JsonProperty("protein_g")
    private BigDecimal proteinG;

    // 지방(g)
    @JsonProperty("fat_g")
    private BigDecimal fatG;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

