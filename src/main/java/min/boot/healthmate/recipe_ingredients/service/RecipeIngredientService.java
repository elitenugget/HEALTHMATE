package min.boot.healthmate.recipe_ingredients.service;

import min.boot.healthmate.foods.entity.Food;
import min.boot.healthmate.recipes.entity.Recipe;
import org.springframework.data.domain.Pageable;
import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.recipe_ingredients.dto.RecipeIngredientDto;
import min.boot.healthmate.recipe_ingredients.entity.RecipeIngredient;
import min.boot.healthmate.recipe_ingredients.repository.RecipeIngredientRepository;
import min.boot.healthmate.recipes.repository.RecipeRepository;
import min.boot.healthmate.foods.repository.FoodRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 레시피 재료의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class RecipeIngredientService {

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 레시피 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final RecipeIngredientRepository recipeIngredientRepository;
    // 레시피 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final RecipeRepository recipeRepository;
    // 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final FoodRepository foodRepository;

    // 현재 회원이 조회할 수 있는 레시피 재료 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<RecipeIngredientDto> findAllRecipeIngredients() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<RecipeIngredient> recipeIngredients = recipeIngredientRepository.findByRecipeIdIn(recipeIds());
            List<RecipeIngredientDto> recipeIngredientDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (RecipeIngredient recipeIngredient : recipeIngredients) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                RecipeIngredientDto recipeIngredientDto = new RecipeIngredientDto();
                recipeIngredientDto.setRecipeIngredientId(recipeIngredient.getRecipeIngredientId());
                recipeIngredientDto.setRecipeId(recipeIngredient.getRecipeId());
                recipeIngredientDto.setFoodId(recipeIngredient.getFoodId());
                recipeIngredientDto.setIngredientAmountG(recipeIngredient.getIngredientAmountG());
                recipeIngredientDto.setDisplayOrder(recipeIngredient.getDisplayOrder());
                recipeIngredientDto.setCreatedAt(recipeIngredient.getCreatedAt());
                recipeIngredientDtos.add(recipeIngredientDto);
            }

            return recipeIngredientDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 재료 목록을 조회할 수 없습니다.");
        }
    }

    // 상위 기록 번호에 속한 레시피 재료을 조회합니다.
    @Transactional(readOnly = true)
    public List<RecipeIngredientDto> findRecipeIngredientsByRecipeId(Long recipeId) {

        if (recipeId == null || recipeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_id는 양수여야 합니다.");
        }
        requireRecipe(recipeId, false);

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!recipeRepository.existsById(recipeId)) {
                throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다. recipe_id=" + recipeId);
            }
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<RecipeIngredient> recipeIngredients = recipeIngredientRepository.findByRecipeIdOrderByDisplayOrderAsc(recipeId);
            List<RecipeIngredientDto> recipeIngredientDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (RecipeIngredient recipeIngredient : recipeIngredients) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                RecipeIngredientDto recipeIngredientDto = new RecipeIngredientDto();
                recipeIngredientDto.setRecipeIngredientId(recipeIngredient.getRecipeIngredientId());
                recipeIngredientDto.setRecipeId(recipeIngredient.getRecipeId());
                recipeIngredientDto.setFoodId(recipeIngredient.getFoodId());
                recipeIngredientDto.setIngredientAmountG(recipeIngredient.getIngredientAmountG());
                recipeIngredientDto.setDisplayOrder(recipeIngredient.getDisplayOrder());
                recipeIngredientDto.setCreatedAt(recipeIngredient.getCreatedAt());
                recipeIngredientDtos.add(recipeIngredientDto);
            }

            return recipeIngredientDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 재료 목록을 조회할 수 없습니다.");
        }
    }

    // 레시피 재료 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public RecipeIngredientDto findRecipeIngredientById(Long recipeIngredientId) {
        if (recipeIngredientId == null || recipeIngredientId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_ingredient_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            RecipeIngredient recipeIngredient = recipeIngredientRepository.findById(recipeIngredientId).orElse(null);
            if (recipeIngredient == null) {
                throw new ResponseStatusException(NOT_FOUND, "레시피 재료를 찾을 수 없습니다. recipe_ingredient_id=" + recipeIngredientId);
            }
            requireRecipe(recipeIngredient.getRecipeId(), false);

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            RecipeIngredientDto recipeIngredientDto = new RecipeIngredientDto();
            recipeIngredientDto.setRecipeIngredientId(recipeIngredient.getRecipeIngredientId());
            recipeIngredientDto.setRecipeId(recipeIngredient.getRecipeId());
            recipeIngredientDto.setFoodId(recipeIngredient.getFoodId());
            recipeIngredientDto.setIngredientAmountG(recipeIngredient.getIngredientAmountG());
            recipeIngredientDto.setDisplayOrder(recipeIngredient.getDisplayOrder());
            recipeIngredientDto.setCreatedAt(recipeIngredient.getCreatedAt());
            return recipeIngredientDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 재료 상세 정보를 조회할 수 없습니다.");
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 레시피 재료을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public RecipeIngredientDto createRecipeIngredient(RecipeIngredientDto recipeIngredientDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (recipeIngredientDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "요청 본문이 필요합니다.");
        }
        if (recipeIngredientDto.getRecipeId() == null || recipeIngredientDto.getRecipeId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_id는 양수여야 합니다.");
        }
        if (recipeIngredientDto.getFoodId() == null || recipeIngredientDto.getFoodId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        if (recipeIngredientDto.getIngredientAmountG() == null
                || recipeIngredientDto.getIngredientAmountG().compareTo(BigDecimal.ZERO) <= 0
                || recipeIngredientDto.getIngredientAmountG().compareTo(new BigDecimal("999999.99")) > 0
                || recipeIngredientDto.getIngredientAmountG().scale() > 2) {
            throw new ResponseStatusException(BAD_REQUEST, "ingredient_amount_g는 0보다 크고 999999.99 이하여야 합니다.");
        }
        if (recipeIngredientDto.getDisplayOrder() == null || recipeIngredientDto.getDisplayOrder() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "display_order는 양수여야 합니다.");
        }

        requireRecipe(recipeIngredientDto.getRecipeId(), true);
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!recipeRepository.existsById(recipeIngredientDto.getRecipeId())) {
            throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다. recipe_id=" + recipeIngredientDto.getRecipeId());
        }

        requireFood(recipeIngredientDto.getFoodId());
        if (!foodRepository.existsById(recipeIngredientDto.getFoodId())) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + recipeIngredientDto.getFoodId());
        }
        if (recipeIngredientRepository.existsByRecipeIdAndDisplayOrder(
                recipeIngredientDto.getRecipeId(),
                recipeIngredientDto.getDisplayOrder()
        )) {
            throw new ResponseStatusException(CONFLICT, "같은 레시피에 동일한 display_order를 사용할 수 없습니다.");
        }

        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        RecipeIngredient recipeIngredient = new RecipeIngredient();
        recipeIngredient.setRecipeId(recipeIngredientDto.getRecipeId());
        recipeIngredient.setFoodId(recipeIngredientDto.getFoodId());
        recipeIngredient.setIngredientAmountG(recipeIngredientDto.getIngredientAmountG());
        recipeIngredient.setDisplayOrder(recipeIngredientDto.getDisplayOrder());
        recipeIngredient.setCreatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            RecipeIngredient savedIngredient = recipeIngredientRepository.save(recipeIngredient);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            recipeIngredientRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            RecipeIngredientDto savedDto = new RecipeIngredientDto();
            savedDto.setRecipeIngredientId(savedIngredient.getRecipeIngredientId());
            savedDto.setRecipeId(savedIngredient.getRecipeId());
            savedDto.setFoodId(savedIngredient.getFoodId());
            savedDto.setIngredientAmountG(savedIngredient.getIngredientAmountG());
            savedDto.setDisplayOrder(savedIngredient.getDisplayOrder());
            savedDto.setCreatedAt(savedIngredient.getCreatedAt());
            return savedDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "레시피 재료를 저장할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 재료를 저장할 수 없습니다.");
        }
    }

    // 기존 레시피 재료을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public RecipeIngredientDto updateRecipeIngredient(
            Long recipeIngredientId,
            RecipeIngredientDto recipeIngredientDto
    ) {
        if (recipeIngredientId == null || recipeIngredientId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_ingredient_id는 양수여야 합니다.");
        }
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (recipeIngredientDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "요청 본문이 필요합니다.");
        }
        if (recipeIngredientDto.getRecipeId() == null || recipeIngredientDto.getRecipeId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_id는 양수여야 합니다.");
        }
        if (recipeIngredientDto.getFoodId() == null || recipeIngredientDto.getFoodId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "food_id는 양수여야 합니다.");
        }
        if (recipeIngredientDto.getIngredientAmountG() == null
                || recipeIngredientDto.getIngredientAmountG().compareTo(BigDecimal.ZERO) <= 0
                || recipeIngredientDto.getIngredientAmountG().compareTo(new BigDecimal("999999.99")) > 0
                || recipeIngredientDto.getIngredientAmountG().scale() > 2) {
            throw new ResponseStatusException(BAD_REQUEST, "ingredient_amount_g는 0보다 크고 999999.99 이하여야 합니다.");
        }
        if (recipeIngredientDto.getDisplayOrder() == null || recipeIngredientDto.getDisplayOrder() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "display_order는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        RecipeIngredient recipeIngredient = recipeIngredientRepository.findById(recipeIngredientId).orElse(null);
        if (recipeIngredient == null) {
            throw new ResponseStatusException(NOT_FOUND, "레시피 재료를 찾을 수 없습니다. recipe_ingredient_id=" + recipeIngredientId);
        }
        requireRecipe(recipeIngredient.getRecipeId(), true);

        requireRecipe(recipeIngredientDto.getRecipeId(), true);
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!recipeRepository.existsById(recipeIngredientDto.getRecipeId())) {
            throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다. recipe_id=" + recipeIngredientDto.getRecipeId());
        }

        requireFood(recipeIngredientDto.getFoodId());
        if (!foodRepository.existsById(recipeIngredientDto.getFoodId())) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다. food_id=" + recipeIngredientDto.getFoodId());
        }
        if (recipeIngredientRepository.existsByRecipeIdAndDisplayOrderAndRecipeIngredientIdNot(
                recipeIngredientDto.getRecipeId(),
                recipeIngredientDto.getDisplayOrder(),
                recipeIngredientId
        )) {
            throw new ResponseStatusException(CONFLICT, "같은 레시피에 동일한 display_order를 사용할 수 없습니다.");
        }

        recipeIngredient.setRecipeId(recipeIngredientDto.getRecipeId());
        recipeIngredient.setFoodId(recipeIngredientDto.getFoodId());
        recipeIngredient.setIngredientAmountG(recipeIngredientDto.getIngredientAmountG());
        recipeIngredient.setDisplayOrder(recipeIngredientDto.getDisplayOrder());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            RecipeIngredient savedIngredient = recipeIngredientRepository.save(recipeIngredient);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            recipeIngredientRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            RecipeIngredientDto savedDto = new RecipeIngredientDto();
            savedDto.setRecipeIngredientId(savedIngredient.getRecipeIngredientId());
            savedDto.setRecipeId(savedIngredient.getRecipeId());
            savedDto.setFoodId(savedIngredient.getFoodId());
            savedDto.setIngredientAmountG(savedIngredient.getIngredientAmountG());
            savedDto.setDisplayOrder(savedIngredient.getDisplayOrder());
            savedDto.setCreatedAt(savedIngredient.getCreatedAt());
            return savedDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "레시피 재료를 수정할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 재료를 수정할 수 없습니다.");
        }
    }

    // 삭제할 레시피 재료의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteRecipeIngredient(Long recipeIngredientId) {
        if (recipeIngredientId == null || recipeIngredientId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_ingredient_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!recipeIngredientRepository.existsById(recipeIngredientId)) {
            throw new ResponseStatusException(NOT_FOUND, "레시피 재료를 찾을 수 없습니다. recipe_ingredient_id=" + recipeIngredientId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        RecipeIngredient recipeIngredient = recipeIngredientRepository.findById(recipeIngredientId).orElse(null);
        if (recipeIngredient == null) {
            throw new ResponseStatusException(NOT_FOUND, "레시피 재료를 찾을 수 없습니다. recipe_ingredient_id=" + recipeIngredientId);
        }
        requireRecipe(recipeIngredient.getRecipeId(), true);

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            recipeIngredientRepository.deleteById(recipeIngredientId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            recipeIngredientRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "참조 중인 레시피 재료는 삭제할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 재료를 삭제할 수 없습니다.");
        }
    }

    // 기록의 소유자가 로그인 회원인지 확인하고, 다른 회원이면 403 오류를 발생시킵니다.
    private void requireOwner(Long ownerId) {
        if (!userDetailsService.memberId().equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "본인의 데이터만 관리할 수 있습니다.");
        }
    }

    // 공개 항목 또는 본인 항목만 조회할 수 있도록 확인합니다.
    private void requireReadable(Long ownerId, Boolean isPublic) {
        Long currentMemberId = userDetailsService.memberId();
        if (!Boolean.TRUE.equals(isPublic) && !currentMemberId.equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "조회 권한이 없습니다.");
        }
    }

    // 음식의 존재 여부와 공개 범위 또는 소유권을 확인합니다.
    private void requireFood(Long foodId) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Food food = foodRepository.findById(foodId).orElse(null);
        if (food == null) {
            throw new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다.");
        }
        // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
        requireReadable(food.getCreatedByMemberId(), food.getIsPublic());
    }

    // 상위 레시피를 조회할 수 있는지 확인하고, 변경 시에는 본인 소유인지 확인합니다.
    private void requireRecipe(Long recipeId, boolean write) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);
        if (recipe == null) {
            throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다.");
        }
        if (write) requireOwner(recipe.getMemberId());
        else requireReadable(recipe.getMemberId(), recipe.getIsPublic());
    }

    // 조회 가능한 공개 및 본인 레시피의 번호 목록을 만듭니다.
    private List<Long> recipeIds() {
        List<Long> ids = new ArrayList<>();
        for (Recipe recipe : recipeRepository.findByIsPublicTrueOrMemberId(userDetailsService.memberId(), Pageable.unpaged())) {
            ids.add(recipe.getRecipeId());
        }
        return ids;
    }
}
