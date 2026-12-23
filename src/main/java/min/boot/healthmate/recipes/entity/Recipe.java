package min.boot.healthmate.recipes.entity;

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

// 레시피 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor
public class Recipe {

    // 레시피 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recipe_id")
    private Long recipeId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 레시피명
    @Column(name = "recipe_name")
    private String recipeName;

    // 상세 설명
    @Column(name = "description")
    private String description;

    // 레시피의 전체 제공 인분
    @Column(name = "total_serving_count")
    private BigDecimal totalServingCount;

    // 다른 회원에게 공개할지 여부
    @Column(name = "is_public")
    private Boolean isPublic;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

