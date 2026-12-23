package min.boot.healthmate.recipes.repository;

import min.boot.healthmate.recipes.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// 레시피의 DB 접근을 맡습니다. JpaRepository의 기본 CRUD와 이름 기반 Query Method를 사용합니다.
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    // 공개 항목과 본인이 등록한 항목을 페이지 단위로 조회합니다.
    Page<Recipe> findByIsPublicTrueOrMemberId(Long memberId, Pageable pageable);

    // 이름의 부분 일치(대소문자 무시)와 공개 또는 본인 조건을 함께 적용하여 페이지로 반환합니다.
    Page<Recipe> findByRecipeNameContainingIgnoreCaseAndIsPublicTrueOrRecipeNameContainingIgnoreCaseAndMemberId(
            String publicKeyword, String ownKeyword, Long memberId, Pageable pageable
    );
}

