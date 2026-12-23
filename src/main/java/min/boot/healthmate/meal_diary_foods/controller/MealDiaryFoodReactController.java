package min.boot.healthmate.meal_diary_foods.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 식단의 섭취 음식의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class MealDiaryFoodReactController {

    // 식단의 섭취 음식 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/MealDiaryFoodSelectView")
    public String mealDiaryFoodSelectView() {
        return "./meal_diaries/meal_diary_axiosreact";
    }
}

