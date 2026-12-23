package min.boot.healthmate.body_measurements.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.body_measurements.dto.BodyMeasurementDto;
import min.boot.healthmate.body_measurements.entity.BodyMeasurement;
import min.boot.healthmate.body_measurements.repository.BodyMeasurementRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 신체 측정의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class BodyMeasurementService {

    // 숫자 입력값의 허용 범위를 검사하는 기준값입니다.
    private static final BigDecimal MAX_MEASUREMENT_VALUE = new BigDecimal("999.99");

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 신체 측정 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final BodyMeasurementRepository bodyMeasurementRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 신체 측정 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<BodyMeasurementDto> findAllBodyMeasurements() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<BodyMeasurement> bodyMeasurements = bodyMeasurementRepository.findByMemberId(userDetailsService.memberId());
            List<BodyMeasurementDto> bodyMeasurementDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (BodyMeasurement bodyMeasurement : bodyMeasurements) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                BodyMeasurementDto bodyMeasurementDto = new BodyMeasurementDto();
                bodyMeasurementDto.setMeasurementId(bodyMeasurement.getMeasurementId());
                bodyMeasurementDto.setMemberId(bodyMeasurement.getMemberId());
                bodyMeasurementDto.setMeasuredDate(bodyMeasurement.getMeasuredDate());
                bodyMeasurementDto.setWeightKg(bodyMeasurement.getWeightKg());
                bodyMeasurementDto.setBodyFatPercent(bodyMeasurement.getBodyFatPercent());
                bodyMeasurementDto.setMuscleMassKg(bodyMeasurement.getMuscleMassKg());
                bodyMeasurementDto.setMemo(bodyMeasurement.getMemo());
                bodyMeasurementDto.setCreatedAt(bodyMeasurement.getCreatedAt());
                bodyMeasurementDtos.add(bodyMeasurementDto);
            }

            return bodyMeasurementDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "신체 측정 목록을 조회할 수 없습니다."
            );
        }
    }

    // 시작일과 종료일을 지정하여 회원의 해당 기간 신체 측정을 조회합니다.
    @Transactional(readOnly = true)
    public List<BodyMeasurementDto> findBodyMeasurementsByPeriod(Long memberId, LocalDate startDate, LocalDate endDate) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new ResponseStatusException(BAD_REQUEST, "시작일과 종료일을 올바르게 입력해 주세요.");
        }

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
            }
            List<BodyMeasurement> measurements = bodyMeasurementRepository
                    .findByMemberIdAndMeasuredDateBetweenOrderByMeasuredDateDescMeasurementIdDesc(memberId, startDate, endDate);
            List<BodyMeasurementDto> results = new ArrayList<>();
            for (BodyMeasurement measurement : measurements) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                BodyMeasurementDto dto = new BodyMeasurementDto();
                dto.setMeasurementId(measurement.getMeasurementId());
                dto.setMemberId(measurement.getMemberId());
                dto.setMeasuredDate(measurement.getMeasuredDate());
                dto.setWeightKg(measurement.getWeightKg());
                dto.setBodyFatPercent(measurement.getBodyFatPercent());
                dto.setMuscleMassKg(measurement.getMuscleMassKg());
                dto.setMemo(measurement.getMemo());
                dto.setCreatedAt(measurement.getCreatedAt());
                results.add(dto);
            }
            return results;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "기간별 신체 측정 기록을 조회할 수 없습니다.");
        }
    }

    // 회원의 최신 신체 측정을 날짜와 번호 기준으로 조회합니다.
    @Transactional(readOnly = true)
    public BodyMeasurementDto findLatestBodyMeasurementByMemberId(Long memberId) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberId)) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }

        try {
            BodyMeasurement bodyMeasurement = bodyMeasurementRepository
                    .findFirstByMemberIdOrderByMeasuredDateDescMeasurementIdDesc(memberId)
                    .orElse(null);
            if (bodyMeasurement == null) {
                return null;
            }

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            BodyMeasurementDto bodyMeasurementDto = new BodyMeasurementDto();
            bodyMeasurementDto.setMeasurementId(bodyMeasurement.getMeasurementId());
            bodyMeasurementDto.setMemberId(bodyMeasurement.getMemberId());
            bodyMeasurementDto.setMeasuredDate(bodyMeasurement.getMeasuredDate());
            bodyMeasurementDto.setWeightKg(bodyMeasurement.getWeightKg());
            bodyMeasurementDto.setBodyFatPercent(bodyMeasurement.getBodyFatPercent());
            bodyMeasurementDto.setMuscleMassKg(bodyMeasurement.getMuscleMassKg());
            bodyMeasurementDto.setMemo(bodyMeasurement.getMemo());
            bodyMeasurementDto.setCreatedAt(bodyMeasurement.getCreatedAt());
            return bodyMeasurementDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "최근 신체 측정 기록을 조회할 수 없습니다.");
        }
    }

    // 신체 측정 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public BodyMeasurementDto findBodyMeasurementById(Long measurementId) {
        if (measurementId == null || measurementId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "measurement_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            BodyMeasurement bodyMeasurement = bodyMeasurementRepository.findById(measurementId).orElse(null);
            if (bodyMeasurement == null) {
                throw new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다. measurement_id=" + measurementId);
            }
            // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
            requireOwner(bodyMeasurement.getMemberId());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            BodyMeasurementDto bodyMeasurementDto = new BodyMeasurementDto();
            bodyMeasurementDto.setMeasurementId(bodyMeasurement.getMeasurementId());
            bodyMeasurementDto.setMemberId(bodyMeasurement.getMemberId());
            bodyMeasurementDto.setMeasuredDate(bodyMeasurement.getMeasuredDate());
            bodyMeasurementDto.setWeightKg(bodyMeasurement.getWeightKg());
            bodyMeasurementDto.setBodyFatPercent(bodyMeasurement.getBodyFatPercent());
            bodyMeasurementDto.setMuscleMassKg(bodyMeasurement.getMuscleMassKg());
            bodyMeasurementDto.setMemo(bodyMeasurement.getMemo());
            bodyMeasurementDto.setCreatedAt(bodyMeasurement.getCreatedAt());
            return bodyMeasurementDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "신체 측정 기록을 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 신체 측정을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public BodyMeasurementDto insertBodyMeasurement(BodyMeasurementDto bodyMeasurementDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (bodyMeasurementDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "신체 측정 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        bodyMeasurementDto.setMemberId(requestedMember(bodyMeasurementDto.getMemberId()));
        if (bodyMeasurementDto.getMemberId() == null || bodyMeasurementDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getMeasuredDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "measured_date는 필수입니다.");
        }

                if (bodyMeasurementDto.getWeightKg() != null && bodyMeasurementDto.getWeightKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "weight_kg" + "는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getWeightKg() != null && (bodyMeasurementDto.getWeightKg().compareTo(MAX_MEASUREMENT_VALUE) > 0 || bodyMeasurementDto.getWeightKg().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "weight_kg" + "는 정수 3자리와 소수 2자리 이하여야 합니다."
            );
        }
                if (bodyMeasurementDto.getBodyFatPercent() != null && bodyMeasurementDto.getBodyFatPercent().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "body_fat_percent" + "는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getBodyFatPercent() != null && (bodyMeasurementDto.getBodyFatPercent().compareTo(MAX_MEASUREMENT_VALUE) > 0 || bodyMeasurementDto.getBodyFatPercent().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "body_fat_percent" + "는 정수 3자리와 소수 2자리 이하여야 합니다."
            );
        }
                if (bodyMeasurementDto.getMuscleMassKg() != null && bodyMeasurementDto.getMuscleMassKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "muscle_mass_kg" + "는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getMuscleMassKg() != null && (bodyMeasurementDto.getMuscleMassKg().compareTo(MAX_MEASUREMENT_VALUE) > 0 || bodyMeasurementDto.getMuscleMassKg().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "muscle_mass_kg" + "는 정수 3자리와 소수 2자리 이하여야 합니다."
            );
        }

        if (bodyMeasurementDto.getMemo() != null && bodyMeasurementDto.getMemo().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 500자 이하여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(bodyMeasurementDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + bodyMeasurementDto.getMemberId());
        }

        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        BodyMeasurement bodyMeasurement = new BodyMeasurement();
        bodyMeasurement.setMemberId(bodyMeasurementDto.getMemberId());
        bodyMeasurement.setMeasuredDate(bodyMeasurementDto.getMeasuredDate());
        bodyMeasurement.setWeightKg(bodyMeasurementDto.getWeightKg());
        bodyMeasurement.setBodyFatPercent(bodyMeasurementDto.getBodyFatPercent());
        bodyMeasurement.setMuscleMassKg(bodyMeasurementDto.getMuscleMassKg());
        bodyMeasurement.setMemo(bodyMeasurementDto.getMemo());
        bodyMeasurement.setCreatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            BodyMeasurement savedBodyMeasurement = bodyMeasurementRepository.save(bodyMeasurement);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            bodyMeasurementRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            BodyMeasurementDto savedBodyMeasurementDto = new BodyMeasurementDto();
            savedBodyMeasurementDto.setMeasurementId(savedBodyMeasurement.getMeasurementId());
            savedBodyMeasurementDto.setMemberId(savedBodyMeasurement.getMemberId());
            savedBodyMeasurementDto.setMeasuredDate(savedBodyMeasurement.getMeasuredDate());
            savedBodyMeasurementDto.setWeightKg(savedBodyMeasurement.getWeightKg());
            savedBodyMeasurementDto.setBodyFatPercent(savedBodyMeasurement.getBodyFatPercent());
            savedBodyMeasurementDto.setMuscleMassKg(savedBodyMeasurement.getMuscleMassKg());
            savedBodyMeasurementDto.setMemo(savedBodyMeasurement.getMemo());
            savedBodyMeasurementDto.setCreatedAt(savedBodyMeasurement.getCreatedAt());
            return savedBodyMeasurementDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "참조 회원 상태가 변경되어 신체 측정 기록을 등록할 수 없습니다."
            );
        }
    }

    // 기존 신체 측정을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public BodyMeasurementDto updateBodyMeasurement(
            Long measurementId,
            BodyMeasurementDto bodyMeasurementDto
    ) {
        if (measurementId == null || measurementId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "measurement_id는 양수여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!bodyMeasurementRepository.existsById(measurementId)) {
            throw new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다. measurement_id=" + measurementId);
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        BodyMeasurement bodyMeasurement = bodyMeasurementRepository.findById(measurementId).orElse(null);
        if (bodyMeasurement == null) throw new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.");
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(bodyMeasurement.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (bodyMeasurementDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "신체 측정 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        bodyMeasurementDto.setMemberId(requestedMember(bodyMeasurementDto.getMemberId()));
        if (bodyMeasurementDto.getMemberId() == null || bodyMeasurementDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getMeasuredDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "measured_date는 필수입니다.");
        }

                if (bodyMeasurementDto.getWeightKg() != null && bodyMeasurementDto.getWeightKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "weight_kg" + "는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getWeightKg() != null && (bodyMeasurementDto.getWeightKg().compareTo(MAX_MEASUREMENT_VALUE) > 0 || bodyMeasurementDto.getWeightKg().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "weight_kg" + "는 정수 3자리와 소수 2자리 이하여야 합니다."
            );
        }
                if (bodyMeasurementDto.getBodyFatPercent() != null && bodyMeasurementDto.getBodyFatPercent().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "body_fat_percent" + "는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getBodyFatPercent() != null && (bodyMeasurementDto.getBodyFatPercent().compareTo(MAX_MEASUREMENT_VALUE) > 0 || bodyMeasurementDto.getBodyFatPercent().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "body_fat_percent" + "는 정수 3자리와 소수 2자리 이하여야 합니다."
            );
        }
                if (bodyMeasurementDto.getMuscleMassKg() != null && bodyMeasurementDto.getMuscleMassKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "muscle_mass_kg" + "는 양수여야 합니다.");
        }
        if (bodyMeasurementDto.getMuscleMassKg() != null && (bodyMeasurementDto.getMuscleMassKg().compareTo(MAX_MEASUREMENT_VALUE) > 0 || bodyMeasurementDto.getMuscleMassKg().scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "muscle_mass_kg" + "는 정수 3자리와 소수 2자리 이하여야 합니다."
            );
        }

        if (bodyMeasurementDto.getMemo() != null && bodyMeasurementDto.getMemo().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 500자 이하여야 합니다.");
        }
        if (!memberRepository.existsById(bodyMeasurementDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + bodyMeasurementDto.getMemberId());
        }

        bodyMeasurement.setMemberId(bodyMeasurementDto.getMemberId());
        bodyMeasurement.setMeasuredDate(bodyMeasurementDto.getMeasuredDate());
        bodyMeasurement.setWeightKg(bodyMeasurementDto.getWeightKg());
        bodyMeasurement.setBodyFatPercent(bodyMeasurementDto.getBodyFatPercent());
        bodyMeasurement.setMuscleMassKg(bodyMeasurementDto.getMuscleMassKg());
        bodyMeasurement.setMemo(bodyMeasurementDto.getMemo());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            BodyMeasurement savedBodyMeasurement = bodyMeasurementRepository.save(bodyMeasurement);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            bodyMeasurementRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            BodyMeasurementDto savedBodyMeasurementDto = new BodyMeasurementDto();
            savedBodyMeasurementDto.setMeasurementId(savedBodyMeasurement.getMeasurementId());
            savedBodyMeasurementDto.setMemberId(savedBodyMeasurement.getMemberId());
            savedBodyMeasurementDto.setMeasuredDate(savedBodyMeasurement.getMeasuredDate());
            savedBodyMeasurementDto.setWeightKg(savedBodyMeasurement.getWeightKg());
            savedBodyMeasurementDto.setBodyFatPercent(savedBodyMeasurement.getBodyFatPercent());
            savedBodyMeasurementDto.setMuscleMassKg(savedBodyMeasurement.getMuscleMassKg());
            savedBodyMeasurementDto.setMemo(savedBodyMeasurement.getMemo());
            savedBodyMeasurementDto.setCreatedAt(savedBodyMeasurement.getCreatedAt());
            return savedBodyMeasurementDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "참조 회원 상태가 변경되어 신체 측정 기록을 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 신체 측정의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteBodyMeasurement(Long measurementId) {
        if (measurementId == null || measurementId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "measurement_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!bodyMeasurementRepository.existsById(measurementId)) {
            throw new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다. measurement_id=" + measurementId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        BodyMeasurement bodyMeasurement = bodyMeasurementRepository.findById(measurementId).orElse(null);
        if (bodyMeasurement == null) {
            throw new ResponseStatusException(NOT_FOUND, "신체 측정 기록을 찾을 수 없습니다. measurement_id=" + measurementId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(bodyMeasurement.getMemberId());

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            bodyMeasurementRepository.deleteById(measurementId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            bodyMeasurementRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "연관 데이터가 있어 신체 측정 기록을 삭제할 수 없습니다."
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
