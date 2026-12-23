package min.boot.healthmate.members.repository;

import min.boot.healthmate.members.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 회원의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface MemberRepository extends JpaRepository<Member, Long> {
    // 로그인 아이디로 회원을 조회하며, 없을 때를 위해 Optional을 반환합니다.
    Optional<Member> findByLoginId(String loginId);
}

