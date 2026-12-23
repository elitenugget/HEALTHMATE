package min.boot.healthmate.health_goals.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.health_goals.dto.HealthGoalDto;
import min.boot.healthmate.health_goals.entity.HealthGoal;
import min.boot.healthmate.health_goals.repository.HealthGoalRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

// 건강 목표의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class HealthGoalService {

    // 숫자 입력값의 허용 범위를 검사하는 기준값입니다.
    private static final BigDecimal MAX_GOAL_VALUE = new BigDecimal("99999999.99");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> GOAL_TYPES = Set.of("WEIGHT", "CALORIE", "PROTEIN", "EXERCISE");
    // 허용되는 값의 목록입니다. 입력값이 이 목록에 포함되는지 확인합니다.
    private static final Set<String> GOAL_STATUSES = Set.of("ACTIVE", "ACHIEVED", "STOPPED");

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 건강 목표 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final HealthGoalRepository healthGoalRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 건강 목표 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<HealthGoalDto> findAllHealthGoals() {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        List<HealthGoal> healthGoals = healthGoalRepository.findByMemberIdOrderByStartDateDescGoalIdDesc(userDetailsService.memberId());
        List<HealthGoalDto> healthGoalDtos = new ArrayList<>();

        // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
        for (HealthGoal healthGoal : healthGoals) {
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            HealthGoalDto healthGoalDto = new HealthGoalDto();
            healthGoalDto.setGoalId(healthGoal.getGoalId());
            healthGoalDto.setMemberId(healthGoal.getMemberId());
            healthGoalDto.setGoalType(healthGoal.getGoalType());
            healthGoalDto.setTargetValue(healthGoal.getTargetValue());
            healthGoalDto.setTargetUnit(healthGoal.getTargetUnit());
            healthGoalDto.setStartValue(healthGoal.getStartValue());
            healthGoalDto.setStartDate(healthGoal.getStartDate());
            healthGoalDto.setEndDate(healthGoal.getEndDate());
            healthGoalDto.setGoalStatus(healthGoal.getGoalStatus());
            healthGoalDto.setCreatedAt(healthGoal.getCreatedAt());
            healthGoalDto.setUpdatedAt(healthGoal.getUpdatedAt());
            healthGoalDtos.add(healthGoalDto);
        }

        return healthGoalDtos;
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 건강 목표을 조회합니다.
    @Transactional(readOnly = true)
    public List<HealthGoalDto> findHealthGoalsByMemberId(Long memberId, String goalStatus) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (goalStatus != null && !GOAL_STATUSES.contains(goalStatus)) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_status 값이 올바르지 않습니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberId)) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }

        List<HealthGoal> goals;
        if (goalStatus == null) {
            goals = healthGoalRepository.findByMemberIdOrderByStartDateDescGoalIdDesc(memberId);
        } else {
            goals = healthGoalRepository.findByMemberIdAndGoalStatusOrderByStartDateDescGoalIdDesc(memberId, goalStatus);
        }
        List<HealthGoalDto> results = new ArrayList<>();
        for (HealthGoal goal : goals) {
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            HealthGoalDto dto = new HealthGoalDto();
            dto.setGoalId(goal.getGoalId());
            dto.setMemberId(goal.getMemberId());
            dto.setGoalType(goal.getGoalType());
            dto.setTargetValue(goal.getTargetValue());
            dto.setTargetUnit(goal.getTargetUnit());
            dto.setStartValue(goal.getStartValue());
            dto.setStartDate(goal.getStartDate());
            dto.setEndDate(goal.getEndDate());
            dto.setGoalStatus(goal.getGoalStatus());
            dto.setCreatedAt(goal.getCreatedAt());
            dto.setUpdatedAt(goal.getUpdatedAt());
            results.add(dto);
        }
        return results;
    }

    // 건강 목표 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public HealthGoalDto findHealthGoalById(Long goalId) {
        if (goalId == null || goalId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_id는 양수여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!healthGoalRepository.existsById(goalId)) {
            throw new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다. goal_id=" + goalId);
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        HealthGoal healthGoal = healthGoalRepository.findById(goalId).orElse(null);
        if (healthGoal == null) throw new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.");
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(healthGoal.getMemberId());

        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        HealthGoalDto healthGoalDto = new HealthGoalDto();
        healthGoalDto.setGoalId(healthGoal.getGoalId());
        healthGoalDto.setMemberId(healthGoal.getMemberId());
        healthGoalDto.setGoalType(healthGoal.getGoalType());
        healthGoalDto.setTargetValue(healthGoal.getTargetValue());
        healthGoalDto.setTargetUnit(healthGoal.getTargetUnit());
        healthGoalDto.setStartValue(healthGoal.getStartValue());
        healthGoalDto.setStartDate(healthGoal.getStartDate());
        healthGoalDto.setEndDate(healthGoal.getEndDate());
        healthGoalDto.setGoalStatus(healthGoal.getGoalStatus());
        healthGoalDto.setCreatedAt(healthGoal.getCreatedAt());
        healthGoalDto.setUpdatedAt(healthGoal.getUpdatedAt());
        return healthGoalDto;
    }

    // 등록에 필요한 입력값과 권한을 검사하고 건강 목표을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public HealthGoalDto insertHealthGoal(HealthGoalDto healthGoalDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (healthGoalDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "건강 목표 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        healthGoalDto.setMemberId(requestedMember(healthGoalDto.getMemberId()));
        if (healthGoalDto.getMemberId() == null || healthGoalDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (healthGoalDto.getGoalType() == null || !GOAL_TYPES.contains(healthGoalDto.getGoalType())) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_type 값이 올바르지 않습니다.");
        }
        if (healthGoalDto.getTargetValue() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "target_value" + "는 필수입니다.");

        }
        if (healthGoalDto.getTargetValue() != null && healthGoalDto.getTargetValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "target_value" + "는 양수여야 합니다.");
        }
        if (healthGoalDto.getTargetValue() != null && (healthGoalDto.getTargetValue().compareTo(MAX_GOAL_VALUE) > 0 || healthGoalDto.getTargetValue().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "target_value" + "는 정수 8자리와 소수 2자리 이하여야 합니다."
            );
        }

        if (healthGoalDto.getTargetUnit() == null || healthGoalDto.getTargetUnit().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "target_unit은 필수입니다.");
        }
        if (healthGoalDto.getTargetUnit().length() > 20) {
            throw new ResponseStatusException(BAD_REQUEST, "target_unit은 20자 이하여야 합니다.");
        }
        if (healthGoalDto.getStartValue() != null && healthGoalDto.getStartValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "start_value" + "는 양수여야 합니다.");
        }
        if (healthGoalDto.getStartValue() != null && (healthGoalDto.getStartValue().compareTo(MAX_GOAL_VALUE) > 0 || healthGoalDto.getStartValue().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "start_value" + "는 정수 8자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (healthGoalDto.getStartDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "start_date는 필수입니다.");
        }
        if (healthGoalDto.getEndDate() != null
                && healthGoalDto.getEndDate().isBefore(healthGoalDto.getStartDate())) {
            throw new ResponseStatusException(BAD_REQUEST, "end_date는 start_date보다 빠를 수 없습니다.");
        }

        if (healthGoalDto.getGoalStatus() == null || healthGoalDto.getGoalStatus().isBlank()) {
            healthGoalDto.setGoalStatus("ACTIVE");
        }
        if (!GOAL_STATUSES.contains(healthGoalDto.getGoalStatus())) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_status 값이 올바르지 않습니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(healthGoalDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + healthGoalDto.getMemberId());
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        HealthGoal healthGoal = new HealthGoal();
        healthGoal.setMemberId(healthGoalDto.getMemberId());
        healthGoal.setGoalType(healthGoalDto.getGoalType());
        healthGoal.setTargetValue(healthGoalDto.getTargetValue());
        healthGoal.setTargetUnit(healthGoalDto.getTargetUnit());
        healthGoal.setStartValue(healthGoalDto.getStartValue());
        healthGoal.setStartDate(healthGoalDto.getStartDate());
        healthGoal.setEndDate(healthGoalDto.getEndDate());
        healthGoal.setGoalStatus(healthGoalDto.getGoalStatus());
        healthGoal.setCreatedAt(now);
        healthGoal.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            HealthGoal savedHealthGoal = healthGoalRepository.save(healthGoal);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            healthGoalRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            HealthGoalDto savedHealthGoalDto = new HealthGoalDto();
            savedHealthGoalDto.setGoalId(savedHealthGoal.getGoalId());
            savedHealthGoalDto.setMemberId(savedHealthGoal.getMemberId());
            savedHealthGoalDto.setGoalType(savedHealthGoal.getGoalType());
            savedHealthGoalDto.setTargetValue(savedHealthGoal.getTargetValue());
            savedHealthGoalDto.setTargetUnit(savedHealthGoal.getTargetUnit());
            savedHealthGoalDto.setStartValue(savedHealthGoal.getStartValue());
            savedHealthGoalDto.setStartDate(savedHealthGoal.getStartDate());
            savedHealthGoalDto.setEndDate(savedHealthGoal.getEndDate());
            savedHealthGoalDto.setGoalStatus(savedHealthGoal.getGoalStatus());
            savedHealthGoalDto.setCreatedAt(savedHealthGoal.getCreatedAt());
            savedHealthGoalDto.setUpdatedAt(savedHealthGoal.getUpdatedAt());
            return savedHealthGoalDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "참조 회원 상태가 변경되어 건강 목표를 등록할 수 없습니다."
            );
        }
    }

    // 기존 건강 목표을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public HealthGoalDto updateHealthGoal(Long goalId, HealthGoalDto healthGoalDto) {
        if (goalId == null || goalId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        HealthGoal healthGoal = healthGoalRepository.findById(goalId).orElse(null);
        if (healthGoal == null) {
            throw new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다. goal_id=" + goalId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(healthGoal.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (healthGoalDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "건강 목표 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        healthGoalDto.setMemberId(requestedMember(healthGoalDto.getMemberId()));
        if (healthGoalDto.getMemberId() == null || healthGoalDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (healthGoalDto.getGoalType() == null || !GOAL_TYPES.contains(healthGoalDto.getGoalType())) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_type 값이 올바르지 않습니다.");
        }
        if (healthGoalDto.getTargetValue() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "target_value" + "는 필수입니다.");

        }
        if (healthGoalDto.getTargetValue() != null && healthGoalDto.getTargetValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "target_value" + "는 양수여야 합니다.");
        }
        if (healthGoalDto.getTargetValue() != null && (healthGoalDto.getTargetValue().compareTo(MAX_GOAL_VALUE) > 0 || healthGoalDto.getTargetValue().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "target_value" + "는 정수 8자리와 소수 2자리 이하여야 합니다."
            );
        }

        if (healthGoalDto.getTargetUnit() == null || healthGoalDto.getTargetUnit().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "target_unit은 필수입니다.");
        }
        if (healthGoalDto.getTargetUnit().length() > 20) {
            throw new ResponseStatusException(BAD_REQUEST, "target_unit은 20자 이하여야 합니다.");
        }
        if (healthGoalDto.getStartValue() != null && healthGoalDto.getStartValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "start_value" + "는 양수여야 합니다.");
        }
        if (healthGoalDto.getStartValue() != null && (healthGoalDto.getStartValue().compareTo(MAX_GOAL_VALUE) > 0 || healthGoalDto.getStartValue().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "start_value" + "는 정수 8자리와 소수 2자리 이하여야 합니다."
            );
        }
        if (healthGoalDto.getStartDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "start_date는 필수입니다.");
        }
        if (healthGoalDto.getEndDate() != null
                && healthGoalDto.getEndDate().isBefore(healthGoalDto.getStartDate())) {
            throw new ResponseStatusException(BAD_REQUEST, "end_date는 start_date보다 빠를 수 없습니다.");
        }

        if (healthGoalDto.getGoalStatus() == null || healthGoalDto.getGoalStatus().isBlank()) {
            healthGoalDto.setGoalStatus("ACTIVE");
        }
        if (!GOAL_STATUSES.contains(healthGoalDto.getGoalStatus())) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_status 값이 올바르지 않습니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(healthGoalDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + healthGoalDto.getMemberId());
        }

        healthGoal.setMemberId(healthGoalDto.getMemberId());
        healthGoal.setGoalType(healthGoalDto.getGoalType());
        healthGoal.setTargetValue(healthGoalDto.getTargetValue());
        healthGoal.setTargetUnit(healthGoalDto.getTargetUnit());
        healthGoal.setStartValue(healthGoalDto.getStartValue());
        healthGoal.setStartDate(healthGoalDto.getStartDate());
        healthGoal.setEndDate(healthGoalDto.getEndDate());
        healthGoal.setGoalStatus(healthGoalDto.getGoalStatus());
        healthGoal.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            HealthGoal savedHealthGoal = healthGoalRepository.save(healthGoal);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            healthGoalRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            HealthGoalDto savedHealthGoalDto = new HealthGoalDto();
            savedHealthGoalDto.setGoalId(savedHealthGoal.getGoalId());
            savedHealthGoalDto.setMemberId(savedHealthGoal.getMemberId());
            savedHealthGoalDto.setGoalType(savedHealthGoal.getGoalType());
            savedHealthGoalDto.setTargetValue(savedHealthGoal.getTargetValue());
            savedHealthGoalDto.setTargetUnit(savedHealthGoal.getTargetUnit());
            savedHealthGoalDto.setStartValue(savedHealthGoal.getStartValue());
            savedHealthGoalDto.setStartDate(savedHealthGoal.getStartDate());
            savedHealthGoalDto.setEndDate(savedHealthGoal.getEndDate());
            savedHealthGoalDto.setGoalStatus(savedHealthGoal.getGoalStatus());
            savedHealthGoalDto.setCreatedAt(savedHealthGoal.getCreatedAt());
            savedHealthGoalDto.setUpdatedAt(savedHealthGoal.getUpdatedAt());
            return savedHealthGoalDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "참조 회원 상태가 변경되어 건강 목표를 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 건강 목표의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteHealthGoal(Long goalId) {
        if (goalId == null || goalId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "goal_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!healthGoalRepository.existsById(goalId)) {
            throw new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다. goal_id=" + goalId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        HealthGoal healthGoal = healthGoalRepository.findById(goalId).orElse(null);
        if (healthGoal == null) {
            throw new ResponseStatusException(NOT_FOUND, "건강 목표를 찾을 수 없습니다. goal_id=" + goalId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(healthGoal.getMemberId());

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            healthGoalRepository.deleteById(goalId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            healthGoalRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "연관 데이터가 있어 건강 목표를 삭제할 수 없습니다."
            );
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
}
