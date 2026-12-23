package min.boot.healthmate.recipe_ingredients.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 레시피 재료 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "recipe_ingredients")
@Getter
@Setter
@NoArgsConstructor
public class RecipeIngredient {

    // 레시피 재료 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recipe_ingredient_id")
    private Long recipeIngredientId;

    // 레시피 번호
    @Column(name = "recipe_id")
    private Long recipeId;

    // 음식 번호
    @Column(name = "food_id")
    private Long foodId;

    // 레시피에 사용하는 재료량(g)
    @Column(name = "ingredient_amount_g")
    private BigDecimal ingredientAmountG;

    // 목록에 표시할 순서
    @Column(name = "display_order")
    private Long displayOrder;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

