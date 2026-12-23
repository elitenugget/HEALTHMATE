package min.boot.healthmate.security;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import min.boot.healthmate.members.entity.Member;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

// Spring Security 로그인 회원을 조회하고 세션의 회원 식별자를 확인하는 서비스입니다.
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 로그인 아이디로 회원을 조회하고 인증에 사용할 UserDetails를 반환합니다.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String loginId = username.trim().toLowerCase(Locale.ROOT);
        Member member = memberRepository.findByLoginId(loginId).orElse(null);
        if (member == null || member.getPasswordHash() == null
                || !member.getPasswordHash().startsWith("{bcrypt}")) {
            throw new UsernameNotFoundException("회원을 찾을 수 없습니다.");
        }
        return new MemberPrincipal(member);
    }

    // 현재 인증 주체에서 회원 번호를 가져오고 활성 회원 여부를 확인합니다.
    public Long memberId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof MemberPrincipal principal)) {
            throw new ResponseStatusException(UNAUTHORIZED, "로그인이 필요합니다.");
        }
        Member member = memberRepository.findById(principal.getMemberId()).orElse(null);
        if (member == null || !"ACTIVE".equals(member.getMemberStatus())) {
            throw new ResponseStatusException(UNAUTHORIZED, "유효한 회원 세션이 필요합니다.");
        }
        return member.getMemberId();
    }

    @Getter
    public static class MemberPrincipal extends User {

        private final Long memberId;

        public MemberPrincipal(Member member) {
            super(member.getLoginId(), member.getPasswordHash(), "ACTIVE".equals(member.getMemberStatus()),
                    true, true, true, List.of(new SimpleGrantedAuthority("ROLE_USER")));
            this.memberId = member.getMemberId();
        }
    }
}
