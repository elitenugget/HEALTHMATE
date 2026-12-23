package min.boot.healthmate.body_measurements.controller;

import min.boot.healthmate.body_measurements.dto.BodyMeasurementDto;
import min.boot.healthmate.body_measurements.service.BodyMeasurementService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import org.springframework.web.server.ResponseStatusException;

// 신체 측정의 기존 동작을 확인하는 자동 테스트 클래스입니다.
@WebMvcTest({BodyMeasurementController.class, BodyMeasurementReactController.class})
class BodyMeasurementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BodyMeasurementService bodyMeasurementService;

    @Test
    void findAllBodyMeasurementsReturnsEmptyArray() throws Exception {
        when(bodyMeasurementService.findAllBodyMeasurements()).thenReturn(List.of());

        mockMvc.perform(get("/api/body-measurements"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("[]"));
    }

    @Test
    void findAllBodyMeasurementsReturnsSnakeCaseJsonKeys() throws Exception {
        BodyMeasurementDto bodyMeasurement = createBodyMeasurementDto();
        when(bodyMeasurementService.findAllBodyMeasurements()).thenReturn(List.of(bodyMeasurement));

        mockMvc.perform(get("/api/body-measurements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].measurement_id").value(1))
                .andExpect(jsonPath("$[0].member_id").value(2))
                .andExpect(jsonPath("$[0].measured_date").value("2026-12-11"))
                .andExpect(jsonPath("$[0].weight_kg").value(70.25))
                .andExpect(jsonPath("$[0].body_fat_percent").value(18.5))
                .andExpect(jsonPath("$[0].muscle_mass_kg").value(32.1))
                .andExpect(jsonPath("$[0].memo").value("아침 측정"))
                .andExpect(jsonPath("$[0].created_at").value("2026-12-11T08:30:00"));
    }

    @Test
    void findBodyMeasurementByIdReturnsSnakeCaseJsonKeys() throws Exception {
        BodyMeasurementDto bodyMeasurement = createBodyMeasurementDto();
        when(bodyMeasurementService.findBodyMeasurementById(1L)).thenReturn(bodyMeasurement);

        mockMvc.perform(get("/api/body-measurements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurement_id").value(1))
                .andExpect(jsonPath("$.member_id").value(2))
                .andExpect(jsonPath("$.measured_date").value("2026-12-11"))
                .andExpect(jsonPath("$.weight_kg").value(70.25))
                .andExpect(jsonPath("$.body_fat_percent").value(18.5))
                .andExpect(jsonPath("$.muscle_mass_kg").value(32.1))
                .andExpect(jsonPath("$.memo").value("아침 측정"))
                .andExpect(jsonPath("$.created_at").value("2026-12-11T08:30:00"));
    }

    @Test
    void findBodyMeasurementByIdReturnsNotFound() throws Exception {
        when(bodyMeasurementService.findBodyMeasurementById(999999L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다."));

        mockMvc.perform(get("/api/body-measurements/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insertBodyMeasurementReturnsCreatedMeasurement() throws Exception {
        BodyMeasurementDto bodyMeasurement = createBodyMeasurementDto();
        when(bodyMeasurementService.insertBodyMeasurement(
                org.mockito.ArgumentMatchers.any(BodyMeasurementDto.class)
        )).thenReturn(bodyMeasurement);

        mockMvc.perform(post("/api/body-measurements")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "measured_date": "2026-12-11",
                                  "weight_kg": 70.25,
                                  "body_fat_percent": 18.5,
                                  "muscle_mass_kg": 32.1,
                                  "memo": "아침 측정"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.measurement_id").value(1))
                .andExpect(jsonPath("$.member_id").value(2))
                .andExpect(jsonPath("$.measured_date").value("2026-12-11"));
    }

    @Test
    void insertBodyMeasurementReturnsBadRequest() throws Exception {
        when(bodyMeasurementService.insertBodyMeasurement(
                org.mockito.ArgumentMatchers.any(BodyMeasurementDto.class)
        )).thenThrow(new ResponseStatusException(BAD_REQUEST, "measured_date는 필수입니다."));

        mockMvc.perform(post("/api/body-measurements")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "weight_kg": 70.25
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateBodyMeasurementReturnsUpdatedMeasurement() throws Exception {
        BodyMeasurementDto bodyMeasurement = createBodyMeasurementDto();
        bodyMeasurement.setWeightKg(new BigDecimal("68.75"));
        when(bodyMeasurementService.updateBodyMeasurement(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(BodyMeasurementDto.class)
        )).thenReturn(bodyMeasurement);

        mockMvc.perform(put("/api/body-measurements/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "measured_date": "2026-12-11",
                                  "weight_kg": 68.75,
                                  "body_fat_percent": 18.5,
                                  "muscle_mass_kg": 32.1,
                                  "memo": "수정 측정"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurement_id").value(1))
                .andExpect(jsonPath("$.weight_kg").value(68.75));
    }

    @Test
    void updateBodyMeasurementReturnsNotFound() throws Exception {
        when(bodyMeasurementService.updateBodyMeasurement(
                org.mockito.ArgumentMatchers.eq(999999L),
                org.mockito.ArgumentMatchers.any(BodyMeasurementDto.class)
        )).thenThrow(new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다."));

        mockMvc.perform(put("/api/body-measurements/999999")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "measured_date": "2026-12-11"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBodyMeasurementReturnsBadRequest() throws Exception {
        when(bodyMeasurementService.updateBodyMeasurement(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(BodyMeasurementDto.class)
        )).thenThrow(new ResponseStatusException(BAD_REQUEST, "measured_date는 필수입니다."));

        mockMvc.perform(put("/api/body-measurements/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": 2,
                                  "weight_kg": 68.75
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteBodyMeasurementReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/body-measurements/1"))
                .andExpect(status().isNoContent());

        verify(bodyMeasurementService).deleteBodyMeasurement(1L);
    }

    @Test
    void deleteBodyMeasurementReturnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다."))
                .when(bodyMeasurementService).deleteBodyMeasurement(999999L);

        mockMvc.perform(delete("/api/body-measurements/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void bodyMeasurementSelectViewReturnsConfiguredViewName() throws Exception {
        mockMvc.perform(get("/BodyMeasurementSelectView"))
                .andExpect(status().isOk())
                .andExpect(view().name("./body_measurements/body_measurement_axiosreact"));
    }

    // 테스트에서 사용할 공통 데이터를 준비합니다.
    private BodyMeasurementDto createBodyMeasurementDto() {
        BodyMeasurementDto bodyMeasurement = new BodyMeasurementDto();
        bodyMeasurement.setMeasurementId(1L);
        bodyMeasurement.setMemberId(2L);
        bodyMeasurement.setMeasuredDate(LocalDate.of(2026, 12, 11));
        bodyMeasurement.setWeightKg(new BigDecimal("70.25"));
        bodyMeasurement.setBodyFatPercent(new BigDecimal("18.50"));
        bodyMeasurement.setMuscleMassKg(new BigDecimal("32.10"));
        bodyMeasurement.setMemo("아침 측정");
        bodyMeasurement.setCreatedAt(LocalDateTime.of(2026, 12, 11, 8, 30));
        return bodyMeasurement;
    }
}
