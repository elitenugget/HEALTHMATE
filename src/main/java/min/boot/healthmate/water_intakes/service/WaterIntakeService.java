package min.boot.healthmate.water_intakes.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.water_intakes.dto.WaterIntakeDto;
import min.boot.healthmate.water_intakes.entity.WaterIntake;
import min.boot.healthmate.water_intakes.repository.WaterIntakeRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 수분 섭취 기록의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class WaterIntakeService {

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 수분 섭취 기록 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final WaterIntakeRepository waterIntakeRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 수분 섭취 기록 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<WaterIntakeDto> findAllWaterIntakes() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<WaterIntake> waterIntakes = waterIntakeRepository.findByMemberId(userDetailsService.memberId());
            List<WaterIntakeDto> waterIntakeDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (WaterIntake waterIntake : waterIntakes) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                WaterIntakeDto waterIntakeDto = new WaterIntakeDto();
                waterIntakeDto.setWaterIntakeId(waterIntake.getWaterIntakeId());
                waterIntakeDto.setMemberId(waterIntake.getMemberId());
                waterIntakeDto.setIntakeAt(waterIntake.getIntakeAt());
                waterIntakeDto.setIntakeMl(waterIntake.getIntakeMl());
                waterIntakeDto.setMemo(waterIntake.getMemo());
                waterIntakeDto.setCreatedAt(waterIntake.getCreatedAt());
                waterIntakeDtos.add(waterIntakeDto);
            }

            return waterIntakeDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "수분 섭취 목록을 조회할 수 없습니다."
            );
        }
    }

    // 회원 번호를 받아 오늘 날짜의 수분 섭취 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<WaterIntakeDto> findTodayWaterIntakesByMemberId(Long memberId) {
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
            LocalDate today = LocalDate.now();
            LocalDateTime startAt = today.atStartOfDay();
            LocalDateTime endAt = today.plusDays(1).atStartOfDay();
            List<WaterIntake> waterIntakes = waterIntakeRepository
                    .findByMemberIdAndIntakeAtGreaterThanEqualAndIntakeAtLessThanOrderByIntakeAtAsc(
                            memberId,
                            startAt,
                            endAt
                    );
            List<WaterIntakeDto> waterIntakeDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (WaterIntake waterIntake : waterIntakes) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                WaterIntakeDto waterIntakeDto = new WaterIntakeDto();
                waterIntakeDto.setWaterIntakeId(waterIntake.getWaterIntakeId());
                waterIntakeDto.setMemberId(waterIntake.getMemberId());
                waterIntakeDto.setIntakeAt(waterIntake.getIntakeAt());
                waterIntakeDto.setIntakeMl(waterIntake.getIntakeMl());
                waterIntakeDto.setMemo(waterIntake.getMemo());
                waterIntakeDto.setCreatedAt(waterIntake.getCreatedAt());
                waterIntakeDtos.add(waterIntakeDto);
            }

            return waterIntakeDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "오늘의 수분 섭취 기록을 조회할 수 없습니다.");
        }
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 수분 섭취 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<WaterIntakeDto> findWaterIntakesByDate(Long memberId, LocalDate date) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (date == null) {
            throw new ResponseStatusException(BAD_REQUEST, "date는 필수입니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(memberId)) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + memberId);
        }

        try {
            LocalDateTime startAt = date.atStartOfDay();
            LocalDateTime endAt = date.plusDays(1).atStartOfDay();
            List<WaterIntake> waterIntakes = waterIntakeRepository
                    .findByMemberIdAndIntakeAtGreaterThanEqualAndIntakeAtLessThanOrderByIntakeAtAsc(
                            memberId,
                            startAt,
                            endAt
                    );
            List<WaterIntakeDto> waterIntakeDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (WaterIntake waterIntake : waterIntakes) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                WaterIntakeDto waterIntakeDto = new WaterIntakeDto();
                waterIntakeDto.setWaterIntakeId(waterIntake.getWaterIntakeId());
                waterIntakeDto.setMemberId(waterIntake.getMemberId());
                waterIntakeDto.setIntakeAt(waterIntake.getIntakeAt());
                waterIntakeDto.setIntakeMl(waterIntake.getIntakeMl());
                waterIntakeDto.setMemo(waterIntake.getMemo());
                waterIntakeDto.setCreatedAt(waterIntake.getCreatedAt());
                waterIntakeDtos.add(waterIntakeDto);
            }

            return waterIntakeDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "선택한 날짜의 수분 섭취 기록을 조회할 수 없습니다.");
        }
    }

    // 수분 섭취 기록 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public WaterIntakeDto findWaterIntakeById(Long waterIntakeId) {
        if (waterIntakeId == null || waterIntakeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "water_intake_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            WaterIntake waterIntake = waterIntakeRepository.findById(waterIntakeId).orElse(null);
            if (waterIntake == null) {
                throw new ResponseStatusException(NOT_FOUND, "수분 섭취 기록을 찾을 수 없습니다. water_intake_id=" + waterIntakeId);
            }
            // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
            requireOwner(waterIntake.getMemberId());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            WaterIntakeDto waterIntakeDto = new WaterIntakeDto();
            waterIntakeDto.setWaterIntakeId(waterIntake.getWaterIntakeId());
            waterIntakeDto.setMemberId(waterIntake.getMemberId());
            waterIntakeDto.setIntakeAt(waterIntake.getIntakeAt());
            waterIntakeDto.setIntakeMl(waterIntake.getIntakeMl());
            waterIntakeDto.setMemo(waterIntake.getMemo());
            waterIntakeDto.setCreatedAt(waterIntake.getCreatedAt());
            return waterIntakeDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "수분 섭취 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 수분 섭취 기록을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public WaterIntakeDto createWaterIntake(WaterIntakeDto waterIntakeDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (waterIntakeDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "요청 본문이 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        waterIntakeDto.setMemberId(requestedMember(waterIntakeDto.getMemberId()));
        if (waterIntakeDto.getMemberId() == null || waterIntakeDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (waterIntakeDto.getIntakeAt() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "intake_at은 필수입니다.");
        }
        if (waterIntakeDto.getIntakeMl() == null
                || waterIntakeDto.getIntakeMl() <= 0
                || waterIntakeDto.getIntakeMl() > 9_999_999_999L) {
            throw new ResponseStatusException(BAD_REQUEST, "intake_ml은 1 이상 9999999999 이하이어야 합니다.");
        }
        if (waterIntakeDto.getMemo() != null && waterIntakeDto.getMemo().length() > 200) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 200자 이하여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(waterIntakeDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + waterIntakeDto.getMemberId());
        }

        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        WaterIntake waterIntake = new WaterIntake();
        waterIntake.setMemberId(waterIntakeDto.getMemberId());
        waterIntake.setIntakeAt(waterIntakeDto.getIntakeAt());
        waterIntake.setIntakeMl(waterIntakeDto.getIntakeMl());
        waterIntake.setMemo(waterIntakeDto.getMemo());
        waterIntake.setCreatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            WaterIntake savedWaterIntake = waterIntakeRepository.save(waterIntake);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            waterIntakeRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            WaterIntakeDto savedDto = new WaterIntakeDto();
            savedDto.setWaterIntakeId(savedWaterIntake.getWaterIntakeId());
            savedDto.setMemberId(savedWaterIntake.getMemberId());
            savedDto.setIntakeAt(savedWaterIntake.getIntakeAt());
            savedDto.setIntakeMl(savedWaterIntake.getIntakeMl());
            savedDto.setMemo(savedWaterIntake.getMemo());
            savedDto.setCreatedAt(savedWaterIntake.getCreatedAt());
            return savedDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "수분 섭취 기록을 저장할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "수분 섭취 기록을 저장할 수 없습니다.");
        }
    }

    // 기존 수분 섭취 기록을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public WaterIntakeDto updateWaterIntake(Long waterIntakeId, WaterIntakeDto waterIntakeDto) {
        if (waterIntakeId == null || waterIntakeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "water_intake_id는 양수여야 합니다.");
        }
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (waterIntakeDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "요청 본문이 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        waterIntakeDto.setMemberId(requestedMember(waterIntakeDto.getMemberId()));
        if (waterIntakeDto.getMemberId() == null || waterIntakeDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (waterIntakeDto.getIntakeAt() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "intake_at은 필수입니다.");
        }
        if (waterIntakeDto.getIntakeMl() == null
                || waterIntakeDto.getIntakeMl() <= 0
                || waterIntakeDto.getIntakeMl() > 9_999_999_999L) {
            throw new ResponseStatusException(BAD_REQUEST, "intake_ml은 1 이상 9999999999 이하이어야 합니다.");
        }
        if (waterIntakeDto.getMemo() != null && waterIntakeDto.getMemo().length() > 200) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 200자 이하여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!waterIntakeRepository.existsById(waterIntakeId)) {
            throw new ResponseStatusException(NOT_FOUND, "수분 섭취 기록을 찾을 수 없습니다. water_intake_id=" + waterIntakeId);
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        WaterIntake waterIntake = waterIntakeRepository.findById(waterIntakeId).orElse(null);
        if (waterIntake == null) throw new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.");
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(waterIntake.getMemberId());
        if (!memberRepository.existsById(waterIntakeDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + waterIntakeDto.getMemberId());
        }

        waterIntake.setMemberId(waterIntakeDto.getMemberId());
        waterIntake.setIntakeAt(waterIntakeDto.getIntakeAt());
        waterIntake.setIntakeMl(waterIntakeDto.getIntakeMl());
        waterIntake.setMemo(waterIntakeDto.getMemo());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            WaterIntake savedWaterIntake = waterIntakeRepository.save(waterIntake);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            waterIntakeRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            WaterIntakeDto savedDto = new WaterIntakeDto();
            savedDto.setWaterIntakeId(savedWaterIntake.getWaterIntakeId());
            savedDto.setMemberId(savedWaterIntake.getMemberId());
            savedDto.setIntakeAt(savedWaterIntake.getIntakeAt());
            savedDto.setIntakeMl(savedWaterIntake.getIntakeMl());
            savedDto.setMemo(savedWaterIntake.getMemo());
            savedDto.setCreatedAt(savedWaterIntake.getCreatedAt());
            return savedDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "수분 섭취 기록을 수정할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "수분 섭취 기록을 수정할 수 없습니다.");
        }
    }

    // 삭제할 수분 섭취 기록의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteWaterIntake(Long waterIntakeId) {
        if (waterIntakeId == null || waterIntakeId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "water_intake_id는 양수여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!waterIntakeRepository.existsById(waterIntakeId)) {
            throw new ResponseStatusException(NOT_FOUND, "수분 섭취 기록을 찾을 수 없습니다. water_intake_id=" + waterIntakeId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(waterIntakeRepository.findById(waterIntakeId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.")).getMemberId());

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            waterIntakeRepository.deleteById(waterIntakeId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            waterIntakeRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "참조 중인 수분 섭취 기록은 삭제할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "수분 섭취 기록을 삭제할 수 없습니다.");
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
