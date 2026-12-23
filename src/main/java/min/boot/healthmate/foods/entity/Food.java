package min.boot.healthmate.foods.entity;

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

// 음식 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "foods")
@Getter
@Setter
@NoArgsConstructor
public class Food {

    // 음식 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "food_id")
    private Long foodId;

    // 음식명
    @Column(name = "food_name")
    private String foodName;

    // 음식 분류
    @Column(name = "food_category")
    private String foodCategory;

    // 영양성분의 기준 제공량(g)
    @Column(name = "serving_size_g")
    private BigDecimal servingSizeG;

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

    // 당류(g)
    @Column(name = "sugar_g")
    private BigDecimal sugarG;

    // 나트륨(mg)
    @Column(name = "sodium_mg")
    private BigDecimal sodiumMg;

    // 다른 회원에게 공개할지 여부
    @Column(name = "is_public")
    private Boolean isPublic;

    // 항목을 등록한 회원의 번호
    @Column(name = "created_by_member_id")
    private Long createdByMemberId;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

