package min.boot.healthmate.recipes.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.recipes.dto.RecipeDto;
import min.boot.healthmate.recipes.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 레시피 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class RecipeController {

    // 레시피 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final RecipeService recipeService;

    // 레시피의 검색어, 정렬 방향과 페이지 조건을 받아 조회 결과를 반환합니다.
    @GetMapping("/api/recipes/search")
    public Page<RecipeDto> searchRecipes(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "sort", defaultValue = "asc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<RecipeDto> result = recipeService.searchRecipes(memberId, keyword, sort, page, size);
        return result;
    }

    // 레시피 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/recipes")
    public List<RecipeDto> findAllRecipes() {
        return recipeService.findAllRecipes();
    }

    // 레시피 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/recipes/{recipeId}")
    public RecipeDto findRecipeById(@PathVariable Long recipeId) {
        return recipeService.findRecipeById(recipeId);
    }

    // 레시피 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/recipes")
    public ResponseEntity<RecipeDto> createRecipe(@RequestBody RecipeDto recipeDto) {
        RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
        return new ResponseEntity<>(savedRecipe, HttpStatus.CREATED);
    }

    // 레시피 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/recipes/{recipeId}")
    public RecipeDto updateRecipe(@PathVariable Long recipeId, @RequestBody RecipeDto recipeDto) {
        return recipeService.updateRecipe(recipeId, recipeDto);
    }

    // 레시피 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/recipes/{recipeId}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long recipeId) {
        recipeService.deleteRecipe(recipeId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

