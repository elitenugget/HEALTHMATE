package min.boot.healthmate.water_intakes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 수분 섭취 기록의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class WaterIntakeReactController {

    // 수분 섭취 기록 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/WaterIntakeSelectView")
    public String waterIntakeSelectView() {
        return "./water_intakes/water_intake_axiosreact";
    }
}

