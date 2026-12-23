package min.boot.healthmate.members.entity;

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
import java.time.LocalDate;
import java.time.LocalDateTime;

// 회원 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "members")
@Getter
@Setter
@NoArgsConstructor
public class Member {

    // 회원 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long memberId;

    // 로그인 아이디
    @Column(name = "login_id")
    private String loginId;

    // 비밀번호를 해시 처리한 저장값
    @Column(name = "password_hash")
    private String passwordHash;

    // 회원 이름
    @Column(name = "name")
    private String name;

    // 회원 상태(ACTIVE, INACTIVE, WITHDRAWN)
    @Column(name = "member_status")
    private String memberStatus;

    // 생년월일
    @Column(name = "birth_date")
    private LocalDate birthDate;

    // 성별(MALE, FEMALE, OTHER)
    @Column(name = "gender")
    private String gender;

    // 키(cm)
    @Column(name = "height_cm")
    private BigDecimal heightCm;

    // 회원의 현재 체중(kg)
    @Column(name = "current_weight_kg")
    private BigDecimal currentWeightKg;

    // 활동 수준(LOW, MODERATE, HIGH)
    @Column(name = "activity_level")
    private String activityLevel;

    // 프로필 이미지 주소
    @Column(name = "profile_image_url")
    private String profileImageUrl;

    // 체중 표시 단위
    @Column(name = "weight_unit")
    private String weightUnit;

    // 길이 표시 단위
    @Column(name = "length_unit")
    private String lengthUnit;

    // 사용 언어 코드(예: ko)
    @Column(name = "language_code")
    private String languageCode;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

