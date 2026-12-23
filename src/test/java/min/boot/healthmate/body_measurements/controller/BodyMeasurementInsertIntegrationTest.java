package min.boot.healthmate.body_measurements.controller;

import com.jayway.jsonpath.JsonPath;
import min.boot.healthmate.members.entity.Member;
import min.boot.healthmate.members.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 신체 측정의 기존 동작을 확인하는 자동 테스트 클래스입니다.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BodyMeasurementInsertIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    void insertBodyMeasurementPersistsAndReturnsSnakeCaseJson() throws Exception {
        String loginId = "test-" + UUID.randomUUID();
        String password = UUID.randomUUID().toString();

        MvcResult csrfResponse = mockMvc.perform(get("/api/members/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) csrfResponse.getRequest().getSession(false);
        String headerName = JsonPath.read(csrfResponse.getResponse().getContentAsString(), "$.header_name");
        String csrfToken = JsonPath.read(csrfResponse.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(post("/api/members")
                        .session(session)
                        .header(headerName, csrfToken)
                        .contentType("application/json")
                        .content("""
                                {
                                  "login_id": "%s",
                                  "password": "%s",
                                  "name": "등록 통합 테스트 회원"
                                }
                                """.formatted(loginId, password)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.password_hash").doesNotExist());

        MvcResult loginResponse = mockMvc.perform(post("/api/members/login")
                        .session(session)
                        .header(headerName, csrfToken)
                        .contentType("application/x-www-form-urlencoded")
                        .param("login_id", loginId)
                        .param("password", password))
                .andExpect(status().isOk())
                .andReturn();
        session = (MockHttpSession) loginResponse.getRequest().getSession(false);

        csrfResponse = mockMvc.perform(get("/api/members/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn();
        csrfToken = JsonPath.read(csrfResponse.getResponse().getContentAsString(), "$.token");
        Member member = memberRepository.findByLoginId(loginId).orElseThrow();
        assertTrue(member.getPasswordHash().startsWith("{bcrypt}"));

        mockMvc.perform(post("/api/body-measurements")
                        .session(session)
                        .header(headerName, csrfToken)
                        .contentType("application/json")
                        .content("""
                                {
                                  "member_id": %d,
                                  "measured_date": "2026-12-11",
                                  "weight_kg": 72.25,
                                  "body_fat_percent": 20.50,
                                  "muscle_mass_kg": 31.75,
                                  "memo": "등록 통합 테스트"
                                }
                                """.formatted(member.getMemberId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.measurement_id").isNumber())
                .andExpect(jsonPath("$.member_id").value(member.getMemberId()))
                .andExpect(jsonPath("$.measured_date").value("2026-12-11"))
                .andExpect(jsonPath("$.weight_kg").value(72.25))
                .andExpect(jsonPath("$.created_at").isNotEmpty());
    }
}
