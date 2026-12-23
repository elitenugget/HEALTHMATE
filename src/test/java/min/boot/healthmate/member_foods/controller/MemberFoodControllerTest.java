package min.boot.healthmate.member_foods.controller;

import min.boot.healthmate.member_foods.dto.MemberFoodDto;
import min.boot.healthmate.member_foods.service.MemberFoodService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// 내 음식의 기존 동작을 확인하는 자동 테스트 클래스입니다.
@WebMvcTest({MemberFoodController.class, MemberFoodReactController.class})
class MemberFoodControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberFoodService memberFoodService;

    @Test
    void findAllMemberFoodsReturnsEmptyArray() throws Exception {
        when(memberFoodService.findAllMemberFoods()).thenReturn(List.of());

        mockMvc.perform(get("/api/member-foods"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("[]"));
    }

    @Test
    void findAllMemberFoodsReturnsSnakeCaseJsonKeys() throws Exception {
        MemberFoodDto memberFood = createMemberFoodDto();
        when(memberFoodService.findAllMemberFoods()).thenReturn(List.of(memberFood));

        mockMvc.perform(get("/api/member-foods"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].member_food_id").value(1))
                .andExpect(jsonPath("$[0].member_id").value(2))
                .andExpect(jsonPath("$[0].food_id").value(3))
                .andExpect(jsonPath("$[0].nickname").value("운동 후 음식"))
                .andExpect(jsonPath("$[0].default_serving_g").value(120.0))
                .andExpect(jsonPath("$[0].is_favorite").value(true))
                .andExpect(jsonPath("$[0].created_at").value("2026-12-11T09:00:00"));
    }

    @Test
    void findMemberFoodByIdReturnsSnakeCaseJsonKeys() throws Exception {
        MemberFoodDto memberFood = createMemberFoodDto();
        when(memberFoodService.findMemberFoodById(1L)).thenReturn(memberFood);

        mockMvc.perform(get("/api/member-foods/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_food_id").value(1))
                .andExpect(jsonPath("$.member_id").value(2))
                .andExpect(jsonPath("$.food_id").value(3))
                .andExpect(jsonPath("$.nickname").value("운동 후 음식"))
                .andExpect(jsonPath("$.default_serving_g").value(120.0))
                .andExpect(jsonPath("$.is_favorite").value(true))
                .andExpect(jsonPath("$.created_at").value("2026-12-11T09:00:00"));
    }

    @Test
    void findMemberFoodByIdReturnsNotFound() throws Exception {
        when(memberFoodService.findMemberFoodById(999999L)).thenThrow(
                new ResponseStatusException(NOT_FOUND, "개인 음식을 찾을 수 없습니다.")
        );

        mockMvc.perform(get("/api/member-foods/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insertMemberFoodReturnsCreatedAndSnakeCaseJsonKeys() throws Exception {
        MemberFoodDto memberFood = createMemberFoodDto();
        when(memberFoodService.insertMemberFood(
                org.mockito.ArgumentMatchers.any(MemberFoodDto.class)
        )).thenReturn(memberFood);

        mockMvc.perform(post("/api/member-foods")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "food_id": 3,
                                  "nickname": "운동 후 음식",
                                  "default_serving_g": 120.00,
                                  "is_favorite": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.member_food_id").value(1))
                .andExpect(jsonPath("$.member_id").value(2))
                .andExpect(jsonPath("$.food_id").value(3))
                .andExpect(jsonPath("$.is_favorite").value(true));
    }

    @Test
    void updateMemberFoodReturnsOkAndSnakeCaseJsonKeys() throws Exception {
        MemberFoodDto memberFood = createMemberFoodDto();
        memberFood.setNickname("수정된 개인 음식");
        when(memberFoodService.updateMemberFood(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(MemberFoodDto.class)
        )).thenReturn(memberFood);

        mockMvc.perform(put("/api/member-foods/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "food_id": 3,
                                  "nickname": "수정된 개인 음식",
                                  "default_serving_g": 120.00,
                                  "is_favorite": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_food_id").value(1))
                .andExpect(jsonPath("$.member_id").value(2))
                .andExpect(jsonPath("$.food_id").value(3))
                .andExpect(jsonPath("$.nickname").value("수정된 개인 음식"));
    }

    @Test
    void deleteMemberFoodReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/member-foods/1"))
                .andExpect(status().isNoContent());

        verify(memberFoodService).deleteMemberFood(1L);
    }

    @Test
    void memberFoodSelectViewReturnsConfiguredViewName() throws Exception {
        mockMvc.perform(get("/MemberFoodSelectView"))
                .andExpect(status().isOk())
                .andExpect(view().name("./foods/food_axiosreact"));
    }

    // 테스트에서 사용할 공통 데이터를 준비합니다.
    private MemberFoodDto createMemberFoodDto() {
        MemberFoodDto memberFood = new MemberFoodDto();
        memberFood.setMemberFoodId(1L);
        memberFood.setMemberId(2L);
        memberFood.setFoodId(3L);
        memberFood.setNickname("운동 후 음식");
        memberFood.setDefaultServingG(new BigDecimal("120.00"));
        memberFood.setIsFavorite(true);
        memberFood.setCreatedAt(LocalDateTime.of(2026, 12, 11, 9, 0));
        return memberFood;
    }
}
