package min.boot.healthmate.meal_diaries.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 식단 기록의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class MealDiaryReactController {

    // 식단 기록 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/MealDiarySelectView")
    public String mealDiarySelectView() {
        return "./meal_diaries/meal_diary_axiosreact";
    }
}

