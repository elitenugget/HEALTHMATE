package min.boot.healthmate.foods.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.foods.dto.FoodDto;
import min.boot.healthmate.foods.service.FoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 음식 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class FoodController {

    // 음식 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final FoodService foodService;

    // 음식의 검색어, 정렬 방향과 페이지 조건을 받아 조회 결과를 반환합니다.
    @GetMapping("/api/foods/search")
    public Page<FoodDto> searchFoods(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "sort", defaultValue = "asc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<FoodDto> result = foodService.searchFoods(memberId, keyword, sort, page, size);
        return result;
    }

    // 음식 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/foods")
    public List<FoodDto> findAllFoods() {
        return foodService.findAllFoods();
    }

    // 음식 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/foods/{foodId}")
    public FoodDto findFoodById(@PathVariable Long foodId) {
        return foodService.findFoodById(foodId);
    }

    // 음식 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/foods")
    public ResponseEntity<FoodDto> insertFood(@RequestBody FoodDto foodDto) {
        FoodDto savedFood = foodService.insertFood(foodDto);
        return new ResponseEntity<>(savedFood, HttpStatus.CREATED);
    }

    // 음식 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/foods/{foodId}")
    public ResponseEntity<FoodDto> updateFood(
            @PathVariable Long foodId,
            @RequestBody FoodDto foodDto
    ) {
        FoodDto updatedFood = foodService.updateFood(foodId, foodDto);
        return new ResponseEntity<>(updatedFood, HttpStatus.OK);
    }

    // 음식 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/foods/{foodId}")
    public ResponseEntity<Void> deleteFood(@PathVariable Long foodId) {
        foodService.deleteFood(foodId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

