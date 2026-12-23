package min.boot.healthmate.members.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// 회원의 요청·응답 값을 담는 DTO입니다. JsonProperty로 JSON 이름을 DB와 같은 snake_case에 맞춥니다.
@Getter
@Setter
@NoArgsConstructor
public class MemberDto {

    // 회원 번호
    @JsonProperty("member_id")
    private Long memberId;

    // 로그인 아이디
    @JsonProperty("login_id")
    private String loginId;

    // 회원가입 시 전달되는 비밀번호(응답에는 노출하지 않음)
    @JsonProperty(value = "password", access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // 회원 이름
    @JsonProperty("name")
    private String name;

    // 회원 상태(ACTIVE, INACTIVE, WITHDRAWN)
    @JsonProperty("member_status")
    private String memberStatus;

    // 생년월일
    @JsonProperty("birth_date")
    private LocalDate birthDate;

    // 성별(MALE, FEMALE, OTHER)
    @JsonProperty("gender")
    private String gender;

    // 키(cm)
    @JsonProperty("height_cm")
    private BigDecimal heightCm;

    // 회원의 현재 체중(kg)
    @JsonProperty("current_weight_kg")
    private BigDecimal currentWeightKg;

    // 활동 수준(LOW, MODERATE, HIGH)
    @JsonProperty("activity_level")
    private String activityLevel;

    // 프로필 이미지 주소
    @JsonProperty("profile_image_url")
    private String profileImageUrl;

    // 체중 표시 단위
    @JsonProperty("weight_unit")
    private String weightUnit;

    // 길이 표시 단위
    @JsonProperty("length_unit")
    private String lengthUnit;

    // 사용 언어 코드(예: ko)
    @JsonProperty("language_code")
    private String languageCode;

    // 최초 생성 시각
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

