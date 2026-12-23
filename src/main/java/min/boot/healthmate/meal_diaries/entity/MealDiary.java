package min.boot.healthmate.meal_diaries.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 식단 기록 테이블과 연결되는 JPA Entity입니다. Column은 Java 필드와 DB 컬럼 이름을 연결합니다.
@Entity
@Table(name = "meal_diaries")
@Getter
@Setter
@NoArgsConstructor
public class MealDiary {

    // 식단 기록 번호 (DB에서 자동 생성되는 기본키)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "meal_diary_id")
    private Long mealDiaryId;

    // 회원 번호
    @Column(name = "member_id")
    private Long memberId;

    // 식사 날짜
    @Column(name = "meal_date")
    private LocalDate mealDate;

    // 식사 구분(BREAKFAST, LUNCH, DINNER, SNACK)
    @Column(name = "meal_type")
    private String mealType;

    // 식사 시각
    @Column(name = "meal_time")
    private LocalDateTime mealTime;

    // 사용자가 작성한 메모
    @Column(name = "memo")
    private String memo;

    // 최초 생성 시각
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

