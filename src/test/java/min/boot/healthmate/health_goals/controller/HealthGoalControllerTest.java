package min.boot.healthmate.health_goals.controller;

import min.boot.healthmate.health_goals.dto.HealthGoalDto;
import min.boot.healthmate.health_goals.service.HealthGoalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.web.server.ResponseStatusException;

// 건강 목표의 기존 동작을 확인하는 자동 테스트 클래스입니다.
@WebMvcTest({HealthGoalController.class, HealthGoalReactController.class})
class HealthGoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HealthGoalService healthGoalService;

    @Test
    void findAllHealthGoalsReturnsEmptyArray() throws Exception {
        when(healthGoalService.findAllHealthGoals()).thenReturn(List.of());

        mockMvc.perform(get("/api/health-goals"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("[]"));
    }

    @Test
    void findAllHealthGoalsReturnsSnakeCaseJsonKeys() throws Exception {
        HealthGoalDto healthGoal = createHealthGoalDto();
        when(healthGoalService.findAllHealthGoals()).thenReturn(List.of(healthGoal));

        mockMvc.perform(get("/api/health-goals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].goal_id").value(1))
                .andExpect(jsonPath("$[0].member_id").value(1))
                .andExpect(jsonPath("$[0].goal_type").value("WEIGHT"))
                .andExpect(jsonPath("$[0].target_value").value(68.5))
                .andExpect(jsonPath("$[0].target_unit").value("kg"))
                .andExpect(jsonPath("$[0].start_value").value(71.5))
                .andExpect(jsonPath("$[0].start_date").value("2026-09-12"))
                .andExpect(jsonPath("$[0].end_date").value("2027-01-09"))
                .andExpect(jsonPath("$[0].goal_status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].created_at").value("2026-09-12T09:00:00"))
                .andExpect(jsonPath("$[0].updated_at").value("2026-09-12T10:00:00"));
    }

    @Test
    void findHealthGoalByIdReturnsSnakeCaseJsonKeys() throws Exception {
        HealthGoalDto healthGoal = createHealthGoalDto();
        when(healthGoalService.findHealthGoalById(1L)).thenReturn(healthGoal);

        mockMvc.perform(get("/api/health-goals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id").value(1))
                .andExpect(jsonPath("$.member_id").value(1))
                .andExpect(jsonPath("$.goal_type").value("WEIGHT"))
                .andExpect(jsonPath("$.target_value").value(68.5))
                .andExpect(jsonPath("$.target_unit").value("kg"))
                .andExpect(jsonPath("$.start_value").value(71.5))
                .andExpect(jsonPath("$.start_date").value("2026-09-12"))
                .andExpect(jsonPath("$.end_date").value("2027-01-09"))
                .andExpect(jsonPath("$.goal_status").value("ACTIVE"))
                .andExpect(jsonPath("$.created_at").value("2026-09-12T09:00:00"))
                .andExpect(jsonPath("$.updated_at").value("2026-09-12T10:00:00"));
    }

    @Test
    void findHealthGoalByIdReturnsNotFound() throws Exception {
        when(healthGoalService.findHealthGoalById(999999L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다."));

        mockMvc.perform(get("/api/health-goals/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insertHealthGoalReturnsCreatedHealthGoal() throws Exception {
        HealthGoalDto healthGoal = createHealthGoalDto();
        when(healthGoalService.insertHealthGoal(
                org.mockito.ArgumentMatchers.any(HealthGoalDto.class)
        )).thenReturn(healthGoal);

        mockMvc.perform(post("/api/health-goals")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 1,
                                  "goal_type": "WEIGHT",
                                  "target_value": 68.5,
                                  "target_unit": "kg",
                                  "start_date": "2026-09-12",
                                  "goal_status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.goal_id").value(1))
                .andExpect(jsonPath("$.member_id").value(1))
                .andExpect(jsonPath("$.goal_type").value("WEIGHT"));
    }

    @Test
    void insertHealthGoalReturnsBadRequest() throws Exception {
        when(healthGoalService.insertHealthGoal(
                org.mockito.ArgumentMatchers.any(HealthGoalDto.class)
        )).thenThrow(new ResponseStatusException(BAD_REQUEST, "target_value는 필수입니다."));

        mockMvc.perform(post("/api/health-goals")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 1,
                                  "goal_type": "WEIGHT",
                                  "target_unit": "kg",
                                  "start_date": "2026-09-12"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateHealthGoalReturnsUpdatedHealthGoal() throws Exception {
        HealthGoalDto healthGoal = createHealthGoalDto();
        healthGoal.setTargetValue(new BigDecimal("65.5"));
        when(healthGoalService.updateHealthGoal(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(HealthGoalDto.class)
        )).thenReturn(healthGoal);

        mockMvc.perform(put("/api/health-goals/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 1,
                                  "goal_type": "WEIGHT",
                                  "target_value": 65.5,
                                  "target_unit": "kg",
                                  "start_date": "2026-09-12",
                                  "goal_status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id").value(1))
                .andExpect(jsonPath("$.target_value").value(65.5));
    }

    @Test
    void updateHealthGoalReturnsNotFound() throws Exception {
        when(healthGoalService.updateHealthGoal(
                org.mockito.ArgumentMatchers.eq(999999L),
                org.mockito.ArgumentMatchers.any(HealthGoalDto.class)
        )).thenThrow(new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다."));

        mockMvc.perform(put("/api/health-goals/999999")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 1,
                                  "goal_type": "WEIGHT",
                                  "target_value": 65.5,
                                  "target_unit": "kg",
                                  "start_date": "2026-09-12"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateHealthGoalReturnsBadRequest() throws Exception {
        when(healthGoalService.updateHealthGoal(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(HealthGoalDto.class)
        )).thenThrow(new ResponseStatusException(BAD_REQUEST, "target_value는 필수입니다."));

        mockMvc.perform(put("/api/health-goals/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 1,
                                  "goal_type": "WEIGHT",
                                  "target_unit": "kg",
                                  "start_date": "2026-09-12"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteHealthGoalReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/health-goals/1"))
                .andExpect(status().isNoContent());

        verify(healthGoalService).deleteHealthGoal(1L);
    }

    @Test
    void deleteHealthGoalReturnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다."))
                .when(healthGoalService).deleteHealthGoal(999999L);

        mockMvc.perform(delete("/api/health-goals/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void healthGoalSelectViewReturnsConfiguredViewName() throws Exception {
        mockMvc.perform(get("/HealthGoalSelectView"))
                .andExpect(status().isOk())
                .andExpect(view().name("./health_goals/health_goal_axiosreact"));
    }

    // 테스트에서 사용할 공통 데이터를 준비합니다.
    private HealthGoalDto createHealthGoalDto() {
        HealthGoalDto healthGoal = new HealthGoalDto();
        healthGoal.setGoalId(1L);
        healthGoal.setMemberId(1L);
        healthGoal.setGoalType("WEIGHT");
        healthGoal.setTargetValue(new BigDecimal("68.5"));
        healthGoal.setTargetUnit("kg");
        healthGoal.setStartValue(new BigDecimal("71.5"));
        healthGoal.setStartDate(LocalDate.of(2026, 9, 12));
        healthGoal.setEndDate(LocalDate.of(2027, 1, 9));
        healthGoal.setGoalStatus("ACTIVE");
        healthGoal.setCreatedAt(LocalDateTime.of(2026, 9, 12, 9, 0));
        healthGoal.setUpdatedAt(LocalDateTime.of(2026, 9, 12, 10, 0));
        return healthGoal;
    }
}
