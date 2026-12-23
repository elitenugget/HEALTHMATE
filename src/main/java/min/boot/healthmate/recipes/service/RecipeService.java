package min.boot.healthmate.recipes.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.recipes.dto.RecipeDto;
import min.boot.healthmate.recipes.entity.Recipe;
import min.boot.healthmate.recipes.repository.RecipeRepository;
import min.boot.healthmate.recipe_ingredients.entity.RecipeIngredient;
import min.boot.healthmate.recipe_ingredients.repository.RecipeIngredientRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

// 레시피의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class RecipeService {

    // 레시피의 허용된 조회 범위에 검색·정렬·페이징 조건을 적용합니다.
    @Transactional(readOnly = true)
    public Page<RecipeDto> searchRecipes(Long memberId, String keyword, String direction, int page, int size) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(BAD_REQUEST, "page는 0 이상, size는 1~100이어야 하며 조회 시작 위치가 너무 크면 안 됩니다.");
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new ResponseStatusException(BAD_REQUEST, "sort는 asc 또는 desc여야 합니다.");
        }
        Sort.Direction order = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        // 정렬 필드와 페이지 번호·크기를 조회 조건으로 구성합니다.
        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(new Sort.Order(order, "recipeName").ignoreCase(), Sort.Order.asc("recipeId")));
        String term = keyword == null ? "" : keyword.trim();

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            Page<Recipe> result;
            if (term.isEmpty()) {
                result = recipeRepository.findByIsPublicTrueOrMemberId(memberId, pageable);
            } else {
                result = recipeRepository.findByRecipeNameContainingIgnoreCaseAndIsPublicTrueOrRecipeNameContainingIgnoreCaseAndMemberId(
                        term, term, memberId, pageable);
            }
            return result.map(this::toSearchDto);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "검색 결과를 조회할 수 없습니다.");
        }
    }

    // 검색 결과에 포함할 Entity 값을 DTO에 옮깁니다.
    private RecipeDto toSearchDto(Recipe recipe) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        RecipeDto recipeDto = new RecipeDto();
        recipeDto.setRecipeId(recipe.getRecipeId());
        recipeDto.setMemberId(recipe.getMemberId());
        recipeDto.setRecipeName(recipe.getRecipeName());
        recipeDto.setDescription(recipe.getDescription());
        recipeDto.setTotalServingCount(recipe.getTotalServingCount());
        recipeDto.setIsPublic(recipe.getIsPublic());
        recipeDto.setCreatedAt(recipe.getCreatedAt());
        recipeDto.setUpdatedAt(recipe.getUpdatedAt());
        return recipeDto;
    }


    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 레시피 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final RecipeRepository recipeRepository;
    // 레시피 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final RecipeIngredientRepository recipeIngredientRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 레시피 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<RecipeDto> findAllRecipes() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<Recipe> recipes = recipeRepository.findByIsPublicTrueOrMemberId(userDetailsService.memberId(), Pageable.unpaged()).getContent();
            List<RecipeDto> recipeDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (Recipe recipe : recipes) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                RecipeDto recipeDto = new RecipeDto();
                recipeDto.setRecipeId(recipe.getRecipeId());
                recipeDto.setMemberId(recipe.getMemberId());
                recipeDto.setRecipeName(recipe.getRecipeName());
                recipeDto.setDescription(recipe.getDescription());
                recipeDto.setTotalServingCount(recipe.getTotalServingCount());
                recipeDto.setIsPublic(recipe.getIsPublic());
                recipeDto.setCreatedAt(recipe.getCreatedAt());
                recipeDto.setUpdatedAt(recipe.getUpdatedAt());
                recipeDtos.add(recipeDto);
            }

            return recipeDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 목록을 조회할 수 없습니다.");
        }
    }

    // 레시피 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public RecipeDto findRecipeById(Long recipeId) {
        if (recipeId == null || recipeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            Recipe recipe = recipeRepository.findById(recipeId).orElse(null);
            if (recipe == null) {
                throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다. recipe_id=" + recipeId);
            }
            // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
            requireReadable(recipe.getMemberId(), recipe.getIsPublic());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            RecipeDto recipeDto = new RecipeDto();
            recipeDto.setRecipeId(recipe.getRecipeId());
            recipeDto.setMemberId(recipe.getMemberId());
            recipeDto.setRecipeName(recipe.getRecipeName());
            recipeDto.setDescription(recipe.getDescription());
            recipeDto.setTotalServingCount(recipe.getTotalServingCount());
            recipeDto.setIsPublic(recipe.getIsPublic());
            recipeDto.setCreatedAt(recipe.getCreatedAt());
            recipeDto.setUpdatedAt(recipe.getUpdatedAt());
            return recipeDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피 상세 정보를 조회할 수 없습니다.");
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 레시피을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public RecipeDto createRecipe(RecipeDto recipeDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (recipeDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "요청 본문이 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        recipeDto.setMemberId(requestedMember(recipeDto.getMemberId()));
        if (recipeDto.getMemberId() == null || recipeDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (recipeDto.getRecipeName() == null || recipeDto.getRecipeName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_name은 필수입니다.");
        }
        if (recipeDto.getRecipeName().length() > 150) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_name은 150자 이하여야 합니다.");
        }
        if (recipeDto.getDescription() != null && recipeDto.getDescription().length() > 1000) {
            throw new ResponseStatusException(BAD_REQUEST, "description은 1000자 이하여야 합니다.");
        }
        if (recipeDto.getTotalServingCount() == null
                || recipeDto.getTotalServingCount().compareTo(BigDecimal.ZERO) <= 0
                || recipeDto.getTotalServingCount().compareTo(new BigDecimal("9999.99")) > 0
                || recipeDto.getTotalServingCount().scale() > 2) {
            throw new ResponseStatusException(BAD_REQUEST, "total_serving_count는 0보다 크고 9999.99 이하여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(recipeDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + recipeDto.getMemberId());
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        Recipe recipe = new Recipe();
        recipe.setMemberId(recipeDto.getMemberId());
        recipe.setRecipeName(recipeDto.getRecipeName().trim());
        recipe.setDescription(recipeDto.getDescription());
        recipe.setTotalServingCount(recipeDto.getTotalServingCount());
        recipe.setIsPublic(Boolean.TRUE.equals(recipeDto.getIsPublic()));
        recipe.setCreatedAt(now);
        recipe.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Recipe savedRecipe = recipeRepository.save(recipe);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            recipeRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            RecipeDto savedDto = new RecipeDto();
            savedDto.setRecipeId(savedRecipe.getRecipeId());
            savedDto.setMemberId(savedRecipe.getMemberId());
            savedDto.setRecipeName(savedRecipe.getRecipeName());
            savedDto.setDescription(savedRecipe.getDescription());
            savedDto.setTotalServingCount(savedRecipe.getTotalServingCount());
            savedDto.setIsPublic(savedRecipe.getIsPublic());
            savedDto.setCreatedAt(savedRecipe.getCreatedAt());
            savedDto.setUpdatedAt(savedRecipe.getUpdatedAt());
            return savedDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "레시피를 저장할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피를 저장할 수 없습니다.");
        }
    }

    // 기존 레시피을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public RecipeDto updateRecipe(Long recipeId, RecipeDto recipeDto) {
        if (recipeId == null || recipeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_id는 양수여야 합니다.");
        }
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (recipeDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "요청 본문이 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        recipeDto.setMemberId(requestedMember(recipeDto.getMemberId()));
        if (recipeDto.getMemberId() == null || recipeDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (recipeDto.getRecipeName() == null || recipeDto.getRecipeName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_name은 필수입니다.");
        }
        if (recipeDto.getRecipeName().length() > 150) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_name은 150자 이하여야 합니다.");
        }
        if (recipeDto.getDescription() != null && recipeDto.getDescription().length() > 1000) {
            throw new ResponseStatusException(BAD_REQUEST, "description은 1000자 이하여야 합니다.");
        }
        if (recipeDto.getTotalServingCount() == null
                || recipeDto.getTotalServingCount().compareTo(BigDecimal.ZERO) <= 0
                || recipeDto.getTotalServingCount().compareTo(new BigDecimal("9999.99")) > 0
                || recipeDto.getTotalServingCount().scale() > 2) {
            throw new ResponseStatusException(BAD_REQUEST, "total_serving_count는 0보다 크고 9999.99 이하여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);
        if (recipe == null) {
            throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다. recipe_id=" + recipeId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(recipe.getMemberId());
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(recipeDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + recipeDto.getMemberId());
        }

        recipe.setMemberId(recipeDto.getMemberId());
        recipe.setRecipeName(recipeDto.getRecipeName().trim());
        recipe.setDescription(recipeDto.getDescription());
        recipe.setTotalServingCount(recipeDto.getTotalServingCount());
        recipe.setIsPublic(Boolean.TRUE.equals(recipeDto.getIsPublic()));
        recipe.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Recipe savedRecipe = recipeRepository.save(recipe);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            recipeRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            RecipeDto savedDto = new RecipeDto();
            savedDto.setRecipeId(savedRecipe.getRecipeId());
            savedDto.setMemberId(savedRecipe.getMemberId());
            savedDto.setRecipeName(savedRecipe.getRecipeName());
            savedDto.setDescription(savedRecipe.getDescription());
            savedDto.setTotalServingCount(savedRecipe.getTotalServingCount());
            savedDto.setIsPublic(savedRecipe.getIsPublic());
            savedDto.setCreatedAt(savedRecipe.getCreatedAt());
            savedDto.setUpdatedAt(savedRecipe.getUpdatedAt());
            return savedDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "레시피를 수정할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피를 수정할 수 없습니다.");
        }
    }

    // 삭제할 레시피의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteRecipe(Long recipeId) {
        if (recipeId == null || recipeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "recipe_id는 양수여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!recipeRepository.existsById(recipeId)) {
            throw new ResponseStatusException(NOT_FOUND, "레시피를 찾을 수 없습니다. recipe_id=" + recipeId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(recipeRepository.findById(recipeId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.")).getMemberId());

        try {
            for (RecipeIngredient ingredient : recipeIngredientRepository.findAll()) {
                if (recipeId.equals(ingredient.getRecipeId())) {
                    // 해당 삭제 메서드를 호출합니다. 상위 기록은 관련 하위 기록 처리 후 삭제됩니다.
                    recipeIngredientRepository.deleteById(ingredient.getRecipeIngredientId());
                }
            }
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            recipeIngredientRepository.flush();
            recipeRepository.deleteById(recipeId);
            recipeRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "레시피의 연관 데이터를 삭제할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "레시피를 삭제할 수 없습니다.");
        }
    }

    // 요청한 회원 번호가 로그인한 회원의 번호와 일치하는지 확인합니다.
    private Long requestedMember(Long requestedId) {
        if (requestedId == null || requestedId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        Long currentMemberId = userDetailsService.memberId();
        if (!currentMemberId.equals(requestedId)) {
            throw new ResponseStatusException(FORBIDDEN, "본인의 데이터만 관리할 수 있습니다.");
        }
        return currentMemberId;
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
}
