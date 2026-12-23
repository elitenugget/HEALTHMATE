package min.boot.healthmate.member_foods.entity;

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

// 내 음식 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "member_foods")
@Getter
@Setter
@NoArgsConstructor
public class MemberFood {

    // 개인 음식 연결 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_food_id")
    private Long memberFoodId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 음식 번호
    @Column(name = "food_id")
    private Long foodId;

    // 개인 음식 별칭
    @Column(name = "nickname")
    private String nickname;

    // 개인 음식의 기본 섭취량(g)
    @Column(name = "default_serving_g")
    private BigDecimal defaultServingG;

    // 즐겨찾기 등록 여부
    @Column(name = "is_favorite")
    private Boolean isFavorite;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

