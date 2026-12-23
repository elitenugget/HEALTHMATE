package min.boot.healthmate.member_foods.repository;

import min.boot.healthmate.member_foods.entity.MemberFood;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// 내 음식의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface MemberFoodRepository extends JpaRepository<MemberFood, Long> {
    // 전달된 회원 번호에 속하는 내 음식의 목록을 조회합니다.
    List<MemberFood> findByMemberId(Long memberId);
    // 회원의 즐겨찾기 상태가 true인 음식 연결만 조회합니다.
    List<MemberFood> findByMemberIdAndIsFavoriteTrue(Long memberId);
    // 회원 번호와 음식 번호가 일치하는 개인 음식 연결을 찾습니다.
    Optional<MemberFood> findByMemberIdAndFoodId(Long memberId, Long foodId);
}

