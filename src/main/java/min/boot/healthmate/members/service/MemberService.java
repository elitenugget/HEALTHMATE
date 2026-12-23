package min.boot.healthmate.members.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.members.dto.MemberDto;
import min.boot.healthmate.members.entity.Member;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

// 회원의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class MemberService {

    // 숫자 입력값의 허용 범위를 검사하는 기준값입니다.
    private static final BigDecimal MAX_MEASUREMENT = new BigDecimal("999.99");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> MEMBER_STATUSES = Set.of("ACTIVE", "INACTIVE", "WITHDRAWN");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> GENDERS = Set.of("MALE", "FEMALE", "OTHER");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> ACTIVITY_LEVELS = Set.of("LOW", "MODERATE", "HIGH");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> WEIGHT_UNITS = Set.of("kg", "lb");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> LENGTH_UNITS = Set.of("cm", "ft");

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;
    // 비밀번호를 해시 처리하는 객체입니다.
    private final PasswordEncoder passwordEncoder;

    // 현재 회원이 조회할 수 있는 회원 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<MemberDto> findAllMembers() {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        List<Member> members = memberRepository.findAllById(List.of(userDetailsService.memberId()));
        List<MemberDto> memberDtos = new ArrayList<>();

        // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
        for (Member member : members) {
            MemberDto memberDto = toMemberDto(member);
            memberDtos.add(memberDto);
        }

        return memberDtos;
    }

    // 회원 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public MemberDto findMemberById(Long memberId) {
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Member member = memberRepository.findById(memberId).orElse(null);
        if (member == null) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(member.getMemberId());
        return toMemberDto(member);
    }

    // 등록에 필요한 입력값과 권한을 검사하고 회원을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public MemberDto insertMember(MemberDto memberDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (memberDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "회원 정보가 필요합니다.");
        }
        if (memberDto.getLoginId() == null || memberDto.getLoginId().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "login_id는 필수입니다.");
        }
        String loginId = memberDto.getLoginId().trim().toLowerCase(Locale.ROOT);
        if (loginId.length() > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "login_id는 100자 이하여야 합니다.");
        }
        memberDto.setLoginId(loginId);
        if (memberDto.getPassword() == null || memberDto.getPassword().isBlank()
                || memberDto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(BAD_REQUEST, "password는 필수이며 UTF-8 기준 72바이트 이하여야 합니다.");
        }
        if (memberRepository.findByLoginId(loginId).isPresent()) {
            throw new ResponseStatusException(CONFLICT, "이미 사용 중인 login_id입니다.");
        }
        if (memberDto.getName() == null || memberDto.getName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "name은 필수입니다.");
        }
        if (memberDto.getName().length() > 50) {
            throw new ResponseStatusException(BAD_REQUEST, "name은 50자 이하여야 합니다.");
        }
        memberDto.setMemberStatus(defaultValue(memberDto.getMemberStatus(), "ACTIVE"));
        if (!MEMBER_STATUSES.contains(memberDto.getMemberStatus())) {
            throw new ResponseStatusException(BAD_REQUEST, "member_status 값이 올바르지 않습니다.");
        }
        if (memberDto.getBirthDate() != null && memberDto.getBirthDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(BAD_REQUEST, "birth_date는 미래일 수 없습니다.");
        }
        memberDto.setGender(optionalValue(memberDto.getGender()));
        if (memberDto.getGender() != null && !GENDERS.contains(memberDto.getGender())) {
            throw new ResponseStatusException(BAD_REQUEST, "gender 값이 올바르지 않습니다.");
        }
        if (memberDto.getHeightCm() != null
                && (memberDto.getHeightCm().compareTo(BigDecimal.ZERO) <= 0
                || memberDto.getHeightCm().compareTo(MAX_MEASUREMENT) > 0
                || memberDto.getHeightCm().scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "height_cm은 양수이며 정수 3자리와 소수 2자리 이하여야 합니다.");
        }
        if (memberDto.getCurrentWeightKg() != null
                && (memberDto.getCurrentWeightKg().compareTo(BigDecimal.ZERO) <= 0
                || memberDto.getCurrentWeightKg().compareTo(MAX_MEASUREMENT) > 0
                || memberDto.getCurrentWeightKg().scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "current_weight_kg은 양수이며 정수 3자리와 소수 2자리 이하여야 합니다.");
        }
        memberDto.setActivityLevel(optionalValue(memberDto.getActivityLevel()));
        if (memberDto.getActivityLevel() != null && !ACTIVITY_LEVELS.contains(memberDto.getActivityLevel())) {
            throw new ResponseStatusException(BAD_REQUEST, "activity_level 값이 올바르지 않습니다.");
        }
        if (memberDto.getProfileImageUrl() != null && memberDto.getProfileImageUrl().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "profile_image_url은 500자 이하여야 합니다.");
        }
        memberDto.setWeightUnit(defaultValue(memberDto.getWeightUnit(), "kg"));
        if (!WEIGHT_UNITS.contains(memberDto.getWeightUnit())) {
            throw new ResponseStatusException(BAD_REQUEST, "weight_unit 값이 올바르지 않습니다.");
        }
        memberDto.setLengthUnit(defaultValue(memberDto.getLengthUnit(), "cm"));
        if (!LENGTH_UNITS.contains(memberDto.getLengthUnit())) {
            throw new ResponseStatusException(BAD_REQUEST, "length_unit 값이 올바르지 않습니다.");
        }
        memberDto.setLanguageCode(defaultValue(memberDto.getLanguageCode(), "ko"));
        if (memberDto.getLanguageCode().length() > 10) {
            throw new ResponseStatusException(BAD_REQUEST, "language_code는 10자 이하여야 합니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        Member member = new Member();
        member.setLoginId(memberDto.getLoginId());
        member.setPasswordHash(passwordEncoder.encode(memberDto.getPassword()));
        member.setName(memberDto.getName());
        member.setMemberStatus(memberDto.getMemberStatus());
        member.setBirthDate(memberDto.getBirthDate());
        member.setGender(memberDto.getGender());
        member.setHeightCm(memberDto.getHeightCm());
        member.setCurrentWeightKg(memberDto.getCurrentWeightKg());
        member.setActivityLevel(memberDto.getActivityLevel());
        member.setProfileImageUrl(memberDto.getProfileImageUrl());
        member.setWeightUnit(memberDto.getWeightUnit());
        member.setLengthUnit(memberDto.getLengthUnit());
        member.setLanguageCode(memberDto.getLanguageCode());
        member.setCreatedAt(now);
        member.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Member savedMember = memberRepository.save(member);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            memberRepository.flush();
            return toMemberDto(savedMember);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "이미 사용 중인 login_id입니다.");
        }
    }

    // 기존 회원을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public MemberDto updateMember(Long memberId, MemberDto memberDto) {
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Member member = memberRepository.findById(memberId).orElse(null);
        if (member == null) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(member.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (memberDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "회원 정보가 필요합니다.");
        }
        if (memberDto.getLoginId() == null || memberDto.getLoginId().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "login_id는 필수입니다.");
        }
        String loginId = memberDto.getLoginId().trim().toLowerCase(Locale.ROOT);
        if (loginId.length() > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "login_id는 100자 이하여야 합니다.");
        }
        memberDto.setLoginId(loginId);
        if (memberDto.getName() == null || memberDto.getName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "name은 필수입니다.");
        }
        if (memberDto.getName().length() > 50) {
            throw new ResponseStatusException(BAD_REQUEST, "name은 50자 이하여야 합니다.");
        }
        memberDto.setMemberStatus(defaultValue(memberDto.getMemberStatus(), "ACTIVE"));
        if (!MEMBER_STATUSES.contains(memberDto.getMemberStatus())) {
            throw new ResponseStatusException(BAD_REQUEST, "member_status 값이 올바르지 않습니다.");
        }
        if (memberDto.getBirthDate() != null && memberDto.getBirthDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(BAD_REQUEST, "birth_date는 미래일 수 없습니다.");
        }
        memberDto.setGender(optionalValue(memberDto.getGender()));
        if (memberDto.getGender() != null && !GENDERS.contains(memberDto.getGender())) {
            throw new ResponseStatusException(BAD_REQUEST, "gender 값이 올바르지 않습니다.");
        }
        if (memberDto.getHeightCm() != null
                && (memberDto.getHeightCm().compareTo(BigDecimal.ZERO) <= 0
                || memberDto.getHeightCm().compareTo(MAX_MEASUREMENT) > 0
                || memberDto.getHeightCm().scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "height_cm은 양수이며 정수 3자리와 소수 2자리 이하여야 합니다.");
        }
        if (memberDto.getCurrentWeightKg() != null
                && (memberDto.getCurrentWeightKg().compareTo(BigDecimal.ZERO) <= 0
                || memberDto.getCurrentWeightKg().compareTo(MAX_MEASUREMENT) > 0
                || memberDto.getCurrentWeightKg().scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "current_weight_kg은 양수이며 정수 3자리와 소수 2자리 이하여야 합니다.");
        }
        memberDto.setActivityLevel(optionalValue(memberDto.getActivityLevel()));
        if (memberDto.getActivityLevel() != null && !ACTIVITY_LEVELS.contains(memberDto.getActivityLevel())) {
            throw new ResponseStatusException(BAD_REQUEST, "activity_level 값이 올바르지 않습니다.");
        }
        if (memberDto.getProfileImageUrl() != null && memberDto.getProfileImageUrl().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "profile_image_url은 500자 이하여야 합니다.");
        }
        memberDto.setWeightUnit(defaultValue(memberDto.getWeightUnit(), "kg"));
        if (!WEIGHT_UNITS.contains(memberDto.getWeightUnit())) {
            throw new ResponseStatusException(BAD_REQUEST, "weight_unit 값이 올바르지 않습니다.");
        }
        memberDto.setLengthUnit(defaultValue(memberDto.getLengthUnit(), "cm"));
        if (!LENGTH_UNITS.contains(memberDto.getLengthUnit())) {
            throw new ResponseStatusException(BAD_REQUEST, "length_unit 값이 올바르지 않습니다.");
        }
        memberDto.setLanguageCode(defaultValue(memberDto.getLanguageCode(), "ko"));
        if (memberDto.getLanguageCode().length() > 10) {
            throw new ResponseStatusException(BAD_REQUEST, "language_code는 10자 이하여야 합니다.");
        }

        member.setLoginId(memberDto.getLoginId());
        member.setName(memberDto.getName());
        member.setMemberStatus(memberDto.getMemberStatus());
        member.setBirthDate(memberDto.getBirthDate());
        member.setGender(memberDto.getGender());
        member.setHeightCm(memberDto.getHeightCm());
        member.setCurrentWeightKg(memberDto.getCurrentWeightKg());
        member.setActivityLevel(memberDto.getActivityLevel());
        member.setProfileImageUrl(memberDto.getProfileImageUrl());
        member.setWeightUnit(memberDto.getWeightUnit());
        member.setLengthUnit(memberDto.getLengthUnit());
        member.setLanguageCode(memberDto.getLanguageCode());
        member.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Member savedMember = memberRepository.save(member);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            memberRepository.flush();
            return toMemberDto(savedMember);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "이미 사용 중인 login_id입니다.");
        }
    }

    // 삭제할 회원의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteMember(Long memberId) {
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberId)) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(memberId);

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            memberRepository.deleteById(memberId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            memberRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "연관 기록이 있는 회원은 삭제할 수 없습니다."
            );
        }
    }

    // 회원의 공개 가능한 필드를 DTO에 옮깁니다. 비밀번호 해시는 응답에 포함하지 않습니다.
    private MemberDto toMemberDto(Member member) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        MemberDto memberDto = new MemberDto();
        memberDto.setMemberId(member.getMemberId());
        memberDto.setLoginId(member.getLoginId());
        memberDto.setName(member.getName());
        memberDto.setMemberStatus(member.getMemberStatus());
        memberDto.setBirthDate(member.getBirthDate());
        memberDto.setGender(member.getGender());
        memberDto.setHeightCm(member.getHeightCm());
        memberDto.setCurrentWeightKg(member.getCurrentWeightKg());
        memberDto.setActivityLevel(member.getActivityLevel());
        memberDto.setProfileImageUrl(member.getProfileImageUrl());
        memberDto.setWeightUnit(member.getWeightUnit());
        memberDto.setLengthUnit(member.getLengthUnit());
        memberDto.setLanguageCode(member.getLanguageCode());
        memberDto.setCreatedAt(member.getCreatedAt());
        memberDto.setUpdatedAt(member.getUpdatedAt());
        return memberDto;
    }

    // 선택 입력값의 공백을 정리해 값이 없으면 null로 반환합니다.
    private String optionalValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }

    // 선택값이 비어 있으면 지정한 기본값을 반환합니다.
    private String defaultValue(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    // 기록의 소유자가 로그인 회원인지 확인하고, 다른 회원이면 403 오류를 발생시킵니다.
    private void requireOwner(Long ownerId) {
        if (!userDetailsService.memberId().equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "본인의 데이터만 관리할 수 있습니다.");
        }
    }
}
