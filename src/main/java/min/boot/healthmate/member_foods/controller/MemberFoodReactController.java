package min.boot.healthmate.member_foods.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 내 음식의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class MemberFoodReactController {

    // 내 음식 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/MemberFoodSelectView")
    public String memberFoodSelectView() {
        return "./foods/food_axiosreact";
    }
}

