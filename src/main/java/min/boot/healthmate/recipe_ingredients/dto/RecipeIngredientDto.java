package min.boot.healthmate.recipe_ingredients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 레시피 재료의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class RecipeIngredientDto {

    // 레시피 재료 번호
    @JsonProperty("recipe_ingredient_id")
    private Long recipeIngredientId;

    // 레시피 번호
    @JsonProperty("recipe_id")
    private Long recipeId;

    // 음식 번호
    @JsonProperty("food_id")
    private Long foodId;

    // 레시피에 사용하는 재료량(g)
    @JsonProperty("ingredient_amount_g")
    private BigDecimal ingredientAmountG;

    // 목록에 표시할 순서
    @JsonProperty("display_order")
    private Long displayOrder;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

