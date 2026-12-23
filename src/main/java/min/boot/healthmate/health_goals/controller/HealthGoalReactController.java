package min.boot.healthmate.health_goals.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 건강 목표의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class HealthGoalReactController {

    // 건강 목표 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/HealthGoalSelectView")
    public String healthGoalSelectView() {
        return "./health_goals/health_goal_axiosreact";
    }
}

