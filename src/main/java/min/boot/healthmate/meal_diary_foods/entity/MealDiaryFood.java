package min.boot.healthmate.meal_diary_foods.entity;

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

// 식단의 섭취 음식 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "meal_diary_foods")
@Getter
@Setter
@NoArgsConstructor
public class MealDiaryFood {

    // 식단에 등록된 음식 기록 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "meal_diary_food_id")
    private Long mealDiaryFoodId;

    // 식단 기록 번호
    @Column(name = "meal_diary_id")
    private Long mealDiaryId;

    // 음식 번호
    @Column(name = "food_id")
    private Long foodId;

    // 실제 섭취량(g)
    @Column(name = "serving_g")
    private BigDecimal servingG;

    // 열량(kcal)
    @Column(name = "calories_kcal")
    private BigDecimal caloriesKcal;

    // 탄수화물(g)
    @Column(name = "carbohydrate_g")
    private BigDecimal carbohydrateG;

    // 단백질(g)
    @Column(name = "protein_g")
    private BigDecimal proteinG;

    // 지방(g)
    @Column(name = "fat_g")
    private BigDecimal fatG;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

