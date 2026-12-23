package min.boot.healthmate.foods.controller;

import min.boot.healthmate.foods.dto.FoodDto;
import min.boot.healthmate.foods.service.FoodService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// 음식의 기존 동작을 확인하는 자동 테스트 클래스입니다.
@WebMvcTest({FoodController.class, FoodReactController.class})
class FoodControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FoodService foodService;

    @Test
    void findAllFoodsReturnsEmptyArray() throws Exception {
        when(foodService.findAllFoods()).thenReturn(List.of());

        mockMvc.perform(get("/api/foods"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("[]"));
    }

    @Test
    void findAllFoodsReturnsSnakeCaseJsonKeys() throws Exception {
        FoodDto food = createFoodDto();
        when(foodService.findAllFoods()).thenReturn(List.of(food));

        mockMvc.perform(get("/api/foods"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].food_id").value(1))
                .andExpect(jsonPath("$[0].food_name").value("현미밥"))
                .andExpect(jsonPath("$[0].food_category").value("GRAIN"))
                .andExpect(jsonPath("$[0].serving_size_g").value(100.0))
                .andExpect(jsonPath("$[0].calories_kcal").value(152.0))
                .andExpect(jsonPath("$[0].carbohydrate_g").value(32.0))
                .andExpect(jsonPath("$[0].protein_g").value(3.0))
                .andExpect(jsonPath("$[0].fat_g").value(1.0))
                .andExpect(jsonPath("$[0].sugar_g").value(0.5))
                .andExpect(jsonPath("$[0].sodium_mg").value(2.0))
                .andExpect(jsonPath("$[0].is_public").value(true))
                .andExpect(jsonPath("$[0].created_by_member_id").value(2))
                .andExpect(jsonPath("$[0].created_at").value("2026-12-11T09:00:00"))
                .andExpect(jsonPath("$[0].updated_at").value("2026-12-11T10:00:00"));
    }

    @Test
    void findFoodByIdReturnsSnakeCaseJsonKeys() throws Exception {
        FoodDto food = createFoodDto();
        when(foodService.findFoodById(1L)).thenReturn(food);

        mockMvc.perform(get("/api/foods/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.food_id").value(1))
                .andExpect(jsonPath("$.food_name").value("현미밥"))
                .andExpect(jsonPath("$.food_category").value("GRAIN"))
                .andExpect(jsonPath("$.serving_size_g").value(100.0))
                .andExpect(jsonPath("$.calories_kcal").value(152.0))
                .andExpect(jsonPath("$.carbohydrate_g").value(32.0))
                .andExpect(jsonPath("$.protein_g").value(3.0))
                .andExpect(jsonPath("$.fat_g").value(1.0))
                .andExpect(jsonPath("$.sugar_g").value(0.5))
                .andExpect(jsonPath("$.sodium_mg").value(2.0))
                .andExpect(jsonPath("$.is_public").value(true))
                .andExpect(jsonPath("$.created_by_member_id").value(2))
                .andExpect(jsonPath("$.created_at").value("2026-12-11T09:00:00"))
                .andExpect(jsonPath("$.updated_at").value("2026-12-11T10:00:00"));
    }

    @Test
    void findFoodByIdReturnsNotFound() throws Exception {
        when(foodService.findFoodById(999999L)).thenThrow(
                new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다.")
        );

        mockMvc.perform(get("/api/foods/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insertFoodReturnsCreatedAndSnakeCaseJsonKeys() throws Exception {
        FoodDto food = createFoodDto();
        when(foodService.insertFood(org.mockito.ArgumentMatchers.any(FoodDto.class)))
                .thenReturn(food);

        mockMvc.perform(post("/api/foods")
                        .contentType("application/json")
                        .content("""
                                {
                                  "food_name": "현미밥",
                                  "serving_size_g": 100.00,
                                  "calories_kcal": 152.00,
                                  "carbohydrate_g": 32.00,
                                  "protein_g": 3.00,
                                  "fat_g": 1.00,
                                  "is_public": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.food_id").value(1))
                .andExpect(jsonPath("$.food_name").value("현미밥"))
                .andExpect(jsonPath("$.created_by_member_id").value(2));
    }

    @Test
    void updateFoodReturnsOkAndSnakeCaseJsonKeys() throws Exception {
        FoodDto food = createFoodDto();
        food.setFoodName("수정 현미밥");
        when(foodService.updateFood(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(FoodDto.class)
        )).thenReturn(food);

        mockMvc.perform(put("/api/foods/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "food_name": "수정 현미밥",
                                  "serving_size_g": 100.00,
                                  "calories_kcal": 152.00,
                                  "carbohydrate_g": 32.00,
                                  "protein_g": 3.00,
                                  "fat_g": 1.00,
                                  "is_public": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.food_id").value(1))
                .andExpect(jsonPath("$.food_name").value("수정 현미밥"))
                .andExpect(jsonPath("$.created_by_member_id").value(2));
    }

    @Test
    void deleteFoodReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/foods/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteFoodReturnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(NOT_FOUND, "음식을 찾을 수 없습니다."))
                .when(foodService).deleteFood(999999L);

        mockMvc.perform(delete("/api/foods/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void foodSelectViewReturnsConfiguredViewName() throws Exception {
        mockMvc.perform(get("/FoodSelectView"))
                .andExpect(status().isOk())
                .andExpect(view().name("./foods/food_axiosreact"));
    }

    // 테스트에서 사용할 공통 데이터를 준비합니다.
    private FoodDto createFoodDto() {
        FoodDto food = new FoodDto();
        food.setFoodId(1L);
        food.setFoodName("현미밥");
        food.setFoodCategory("GRAIN");
        food.setServingSizeG(new BigDecimal("100.00"));
        food.setCaloriesKcal(new BigDecimal("152.00"));
        food.setCarbohydrateG(new BigDecimal("32.00"));
        food.setProteinG(new BigDecimal("3.00"));
        food.setFatG(new BigDecimal("1.00"));
        food.setSugarG(new BigDecimal("0.50"));
        food.setSodiumMg(new BigDecimal("2.00"));
        food.setIsPublic(true);
        food.setCreatedByMemberId(2L);
        food.setCreatedAt(LocalDateTime.of(2026, 12, 11, 9, 0));
        food.setUpdatedAt(LocalDateTime.of(2026, 12, 11, 10, 0));
        return food;
    }
}
