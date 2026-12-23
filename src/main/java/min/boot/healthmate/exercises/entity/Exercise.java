package min.boot.healthmate.exercises.entity;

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

// 운동 종류 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
public class Exercise {

    // 운동 종류 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exercise_id")
    private Long exerciseId;

    // 운동명
    @Column(name = "exercise_name")
    private String exerciseName;

    // 운동 분류(CARDIO, STRENGTH, FLEXIBILITY)
    @Column(name = "exercise_category")
    private String exerciseCategory;

    // 운동의 MET 값
    @Column(name = "met_value")
    private BigDecimal metValue;

    // 기본 운동 시간(분)
    @Column(name = "default_duration_min")
    private Integer defaultDurationMin;

    // 상세 설명
    @Column(name = "description")
    private String description;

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

