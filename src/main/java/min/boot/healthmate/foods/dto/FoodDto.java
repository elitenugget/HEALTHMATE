package min.boot.healthmate.foods.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 음식의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class FoodDto {

    // 음식 번호
    @JsonProperty("food_id")
    private Long foodId;

    // 음식명
    @JsonProperty("food_name")
    private String foodName;

    // 음식 분류
    @JsonProperty("food_category")
    private String foodCategory;

    // 영양성분의 기준 제공량(g)
    @JsonProperty("serving_size_g")
    private BigDecimal servingSizeG;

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

    // 당류(g)
    @JsonProperty("sugar_g")
    private BigDecimal sugarG;

    // 나트륨(mg)
    @JsonProperty("sodium_mg")
    private BigDecimal sodiumMg;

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

