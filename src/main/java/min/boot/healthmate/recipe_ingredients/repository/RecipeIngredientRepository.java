package min.boot.healthmate.recipe_ingredients.repository;

import min.boot.healthmate.recipe_ingredients.entity.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 레시피 재료의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {
    // 상위 번호에 속한 레시피 재료을 표시 순서 오름차순으로 조회합니다.
    List<RecipeIngredient> findByRecipeIdOrderByDisplayOrderAsc(Long recipeId);

    // 상위 번호와 순서 조건으로 중복 존재 여부를 검사합니다.
    boolean existsByRecipeIdAndDisplayOrder(Long recipeId, Long displayOrder);
    // 상위 번호와 순서 조건으로 중복 존재 여부를 검사합니다. 수정할 현재 항목은 중복 검색에서 제외합니다.
    boolean existsByRecipeIdAndDisplayOrderAndRecipeIngredientIdNot(
            Long recipeId,
            Long displayOrder,
            Long recipeIngredientId
    );
    // 허용된 상위 기록 번호 목록에 포함되는 레시피 재료만 조회합니다.
    List<RecipeIngredient> findByRecipeIdIn(List<Long> recipeIds);
}

