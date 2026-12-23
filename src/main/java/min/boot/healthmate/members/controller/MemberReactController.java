package min.boot.healthmate.members.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 회원의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class MemberReactController {

    // 회원 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/MemberSelectView")
    public String memberSelectView() {
        return "./members/member_axiosreact";
    }
}

