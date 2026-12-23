package min.boot.healthmate.recipes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 레시피의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class RecipeReactController {

    // 레시피 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/RecipeSelectView")
    public String recipeSelectView() {
        return "./recipes/recipe_axiosreact";
    }
}

