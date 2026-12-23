package min.boot.healthmate.recipe_ingredients.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.recipe_ingredients.dto.RecipeIngredientDto;
import min.boot.healthmate.recipe_ingredients.service.RecipeIngredientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 레시피 재료 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class RecipeIngredientController {

    // 레시피 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final RecipeIngredientService recipeIngredientService;

    // 레시피 재료 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/recipe-ingredients")
    public List<RecipeIngredientDto> findAllRecipeIngredients() {
        return recipeIngredientService.findAllRecipeIngredients();
    }

    // 레시피 재료 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/recipe-ingredients/{recipeIngredientId}")
    public RecipeIngredientDto findRecipeIngredientById(@PathVariable Long recipeIngredientId) {
        return recipeIngredientService.findRecipeIngredientById(recipeIngredientId);
    }

    // 상위 기록 번호에 속한 레시피 재료을 조회합니다.
    @GetMapping("/api/recipe-ingredients/by-recipe/{recipeId}")
    public ResponseEntity<List<RecipeIngredientDto>> findRecipeIngredientsByRecipeId(@PathVariable Long recipeId) {
        List<RecipeIngredientDto> ingredients = recipeIngredientService.findRecipeIngredientsByRecipeId(recipeId);
        return new ResponseEntity<>(ingredients, HttpStatus.OK);
    }

    // 레시피 재료 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/recipe-ingredients")
    public ResponseEntity<RecipeIngredientDto> createRecipeIngredient(
            @RequestBody RecipeIngredientDto recipeIngredientDto
    ) {
        RecipeIngredientDto savedIngredient = recipeIngredientService.createRecipeIngredient(recipeIngredientDto);
        return new ResponseEntity<>(savedIngredient, HttpStatus.CREATED);
    }

    // 레시피 재료 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/recipe-ingredients/{recipeIngredientId}")
    public RecipeIngredientDto updateRecipeIngredient(
            @PathVariable Long recipeIngredientId,
            @RequestBody RecipeIngredientDto recipeIngredientDto
    ) {
        return recipeIngredientService.updateRecipeIngredient(recipeIngredientId, recipeIngredientDto);
    }

    // 레시피 재료 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/recipe-ingredients/{recipeIngredientId}")
    public ResponseEntity<Void> deleteRecipeIngredient(@PathVariable Long recipeIngredientId) {
        recipeIngredientService.deleteRecipeIngredient(recipeIngredientId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

