package min.boot.healthmate.recipe_ingredients.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 레시피 재료의 기존 화면 템플릿 경로를 반환하는 화면 Controller입니다.
@Controller
public class RecipeIngredientReactController {

    // 레시피 재료 페이지에 연결되는 기존 화면 템플릿 이름을 반환합니다.
    @GetMapping("/RecipeIngredientSelectView")
    public String recipeIngredientSelectView() {
        return "./recipe_ingredients/recipe_ingredient_axiosreact";
    }
}

