package min.boot.healthmate.member_foods.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 내 음식의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class MemberFoodDto {

    // 개인 음식 연결 번호
    @JsonProperty("member_food_id")
    private Long memberFoodId;

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 음식 번호
    @JsonProperty("food_id")
    private Long foodId;

    // 개인 음식 별칭
    @JsonProperty("nickname")
    private String nickname;

    // 개인 음식의 기본 섭취량(g)
    @JsonProperty("default_serving_g")
    private BigDecimal defaultServingG;

    // 즐겨찾기 등록 여부
    @JsonProperty("is_favorite")
    private Boolean isFavorite;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}

