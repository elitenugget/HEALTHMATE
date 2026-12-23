package min.boot.healthmate.members.controller;

import min.boot.healthmate.members.dto.MemberDto;
import min.boot.healthmate.members.service.MemberService;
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
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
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

// 회원의 기존 동작을 확인하는 자동 테스트 클래스입니다.
@WebMvcTest({MemberController.class, MemberReactController.class})
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @Test
    void findAllMembersReturnsEmptyArray() throws Exception {
        when(memberService.findAllMembers()).thenReturn(List.of());

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("[]"));
    }

    @Test
    void findAllMembersReturnsSnakeCaseJsonKeys() throws Exception {
        MemberDto member = createMemberDto();
        when(memberService.findAllMembers()).thenReturn(List.of(member));

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].member_id").value(1))
                .andExpect(jsonPath("$[0].login_id").value("healthmate001"))
                .andExpect(jsonPath("$[0].name").value("테스트 회원"))
                .andExpect(jsonPath("$[0].member_status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].birth_date").value("1990-01-01"))
                .andExpect(jsonPath("$[0].gender").value("FEMALE"))
                .andExpect(jsonPath("$[0].height_cm").value(165.5))
                .andExpect(jsonPath("$[0].current_weight_kg").value(55.5))
                .andExpect(jsonPath("$[0].activity_level").value("MODERATE"))
                .andExpect(jsonPath("$[0].profile_image_url").value("/images/profile.png"))
                .andExpect(jsonPath("$[0].weight_unit").value("kg"))
                .andExpect(jsonPath("$[0].length_unit").value("cm"))
                .andExpect(jsonPath("$[0].language_code").value("ko"))
                .andExpect(jsonPath("$[0].created_at").value("2026-12-11T09:00:00"))
                .andExpect(jsonPath("$[0].updated_at").value("2026-12-11T10:00:00"));
    }

    @Test
    void findMemberByIdReturnsSnakeCaseJsonKeys() throws Exception {
        MemberDto member = createMemberDto();
        when(memberService.findMemberById(1L)).thenReturn(member);

        mockMvc.perform(get("/api/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_id").value(1))
                .andExpect(jsonPath("$.login_id").value("healthmate001"))
                .andExpect(jsonPath("$.name").value("테스트 회원"))
                .andExpect(jsonPath("$.member_status").value("ACTIVE"))
                .andExpect(jsonPath("$.birth_date").value("1990-01-01"))
                .andExpect(jsonPath("$.gender").value("FEMALE"))
                .andExpect(jsonPath("$.height_cm").value(165.5))
                .andExpect(jsonPath("$.current_weight_kg").value(55.5))
                .andExpect(jsonPath("$.activity_level").value("MODERATE"))
                .andExpect(jsonPath("$.profile_image_url").value("/images/profile.png"))
                .andExpect(jsonPath("$.weight_unit").value("kg"))
                .andExpect(jsonPath("$.length_unit").value("cm"))
                .andExpect(jsonPath("$.language_code").value("ko"))
                .andExpect(jsonPath("$.created_at").value("2026-12-11T09:00:00"))
                .andExpect(jsonPath("$.updated_at").value("2026-12-11T10:00:00"));
    }

    @Test
    void findMemberByIdReturnsNotFound() throws Exception {
        when(memberService.findMemberById(999999L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다."));

        mockMvc.perform(get("/api/members/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insertMemberReturnsCreatedMember() throws Exception {
        MemberDto member = createMemberDto();
        when(memberService.insertMember(org.mockito.ArgumentMatchers.any(MemberDto.class)))
                .thenReturn(member);

        mockMvc.perform(post("/api/members")
                        .contentType("application/json")
                        .content("""
                                {
                                  "login_id": "healthmate001",
                                  "name": "테스트 회원",
                                  "member_status": "ACTIVE",
                                  "weight_unit": "kg",
                                  "length_unit": "cm",
                                  "language_code": "ko"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.member_id").value(1))
                .andExpect(jsonPath("$.login_id").value("healthmate001"))
                .andExpect(jsonPath("$.name").value("테스트 회원"));
    }

    @Test
    void updateMemberReturnsUpdatedMember() throws Exception {
        MemberDto member = createMemberDto();
        member.setName("수정된 회원");
        when(memberService.updateMember(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(MemberDto.class)
        )).thenReturn(member);

        mockMvc.perform(put("/api/members/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "login_id": "healthmate001",
                                  "name": "수정된 회원",
                                  "member_status": "ACTIVE",
                                  "weight_unit": "kg",
                                  "length_unit": "cm",
                                  "language_code": "ko"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_id").value(1))
                .andExpect(jsonPath("$.name").value("수정된 회원"));
    }

    @Test
    void updateMemberReturnsNotFound() throws Exception {
        when(memberService.updateMember(
                org.mockito.ArgumentMatchers.eq(999999L),
                org.mockito.ArgumentMatchers.any(MemberDto.class)
        )).thenThrow(new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다."));

        mockMvc.perform(put("/api/members/999999")
                        .contentType("application/json")
                        .content("""
                                {
                                  "login_id": "missing",
                                  "name": "없는 회원"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMemberReturnsBadRequest() throws Exception {
        when(memberService.updateMember(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(MemberDto.class)
        )).thenThrow(new ResponseStatusException(BAD_REQUEST, "name은 필수입니다."));

        mockMvc.perform(put("/api/members/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "login_id": "healthmate001",
                                  "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void insertMemberReturnsConflict() throws Exception {
        when(memberService.insertMember(org.mockito.ArgumentMatchers.any(MemberDto.class)))
                .thenThrow(new ResponseStatusException(CONFLICT, "이미 사용 중인 login_id입니다."));

        mockMvc.perform(post("/api/members")
                        .contentType("application/json")
                        .content("""
                                {
                                  "login_id": "healthmate001",
                                  "name": "중복 회원"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteMemberReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/members/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteMemberReturnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다."))
                .when(memberService).deleteMember(999999L);

        mockMvc.perform(delete("/api/members/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMemberReturnsConflict() throws Exception {
        doThrow(new ResponseStatusException(CONFLICT, "연관 기록이 있습니다."))
                .when(memberService).deleteMember(1L);

        mockMvc.perform(delete("/api/members/1"))
                .andExpect(status().isConflict());
    }

    @Test
    void memberSelectViewReturnsConfiguredViewName() throws Exception {
        mockMvc.perform(get("/MemberSelectView"))
                .andExpect(status().isOk())
                .andExpect(view().name("./members/member_axiosreact"));
    }

    // 테스트에서 사용할 공통 데이터를 준비합니다.
    private MemberDto createMemberDto() {
        MemberDto member = new MemberDto();
        member.setMemberId(1L);
        member.setLoginId("healthmate001");
        member.setName("테스트 회원");
        member.setMemberStatus("ACTIVE");
        member.setBirthDate(LocalDate.of(1990, 1, 1));
        member.setGender("FEMALE");
        member.setHeightCm(new BigDecimal("165.5"));
        member.setCurrentWeightKg(new BigDecimal("55.5"));
        member.setActivityLevel("MODERATE");
        member.setProfileImageUrl("/images/profile.png");
        member.setWeightUnit("kg");
        member.setLengthUnit("cm");
        member.setLanguageCode("ko");
        member.setCreatedAt(LocalDateTime.of(2026, 12, 11, 9, 0));
        member.setUpdatedAt(LocalDateTime.of(2026, 12, 11, 10, 0));
        return member;
    }
}
