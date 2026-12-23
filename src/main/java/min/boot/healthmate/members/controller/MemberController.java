package min.boot.healthmate.members.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService.MemberPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import min.boot.healthmate.members.dto.MemberDto;
import min.boot.healthmate.members.service.MemberService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

// 회원 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class MemberController {

    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberService memberService;

    // Spring Security가 발급한 CSRF 토큰과 요청 헤더 이름을 전달합니다.
    @GetMapping("/api/members/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("header_name", token.getHeaderName(), "token", token.getToken());
    }

    // 세션의 인증 주체를 기준으로 현재 로그인 회원 정보를 조회합니다.
    @GetMapping("/api/members/me")
    public MemberDto currentMember(@AuthenticationPrincipal MemberPrincipal principal) {
        return memberService.findMemberById(principal.getMemberId());
    }

    // 회원 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/members")
    public List<MemberDto> findAllMembers() {
        return memberService.findAllMembers();
    }

    // 회원 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/members/{memberId}")
    public MemberDto findMemberById(@PathVariable Long memberId) {
        return memberService.findMemberById(memberId);
    }

    // 회원 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/members")
    public ResponseEntity<MemberDto> insertMember(@RequestBody MemberDto memberDto) {
        MemberDto savedMember = memberService.insertMember(memberDto);
        return new ResponseEntity<>(savedMember, HttpStatus.CREATED);
    }

    // 회원 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/members/{memberId}")
    public ResponseEntity<MemberDto> updateMember(
            @PathVariable Long memberId,
            @RequestBody MemberDto memberDto
    ) {
        MemberDto updatedMember = memberService.updateMember(memberId, memberDto);
        return new ResponseEntity<>(updatedMember, HttpStatus.OK);
    }

    // 회원 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/members/{memberId}")
    public ResponseEntity<Void> deleteMember(@PathVariable Long memberId,
                                             HttpServletRequest request,
                                             HttpServletResponse response,
                                             Authentication authentication) {
        memberService.deleteMember(memberId);
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        new CookieClearingLogoutHandler("JSESSIONID").logout(request, response, authentication);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

