package min.boot.healthmate.body_measurements.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 신체 측정의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class BodyMeasurementReactController {

    // 신체 측정 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/BodyMeasurementSelectView")
    public String bodyMeasurementSelectView() {
        return "./body_measurements/body_measurement_axiosreact";
    }
}

