package min.boot.healthmate.exercise_routines.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.exercise_routine_items.repository.ExerciseRoutineItemRepository;
import min.boot.healthmate.exercise_routine_items.entity.ExerciseRoutineItem;
import min.boot.healthmate.exercise_routines.dto.ExerciseRoutineDto;
import min.boot.healthmate.exercise_routines.entity.ExerciseRoutine;
import min.boot.healthmate.exercise_routines.repository.ExerciseRoutineRepository;
import min.boot.healthmate.members.repository.MemberRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

// 운동 루틴의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class ExerciseRoutineService {

    // 운동 루틴의 허용된 조회 범위에 검색·정렬·페이징 조건을 적용합니다.
    @Transactional(readOnly = true)
    public Page<ExerciseRoutineDto> searchExerciseRoutines(Long memberId, String keyword, String direction, int page, int size) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        memberId = requestedMember(memberId);
        if (memberId == null || memberId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수여야 합니다.");
        }
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(BAD_REQUEST, "page는 0 이상, size는 1~100이어야 하며 조회 시작 위치가 너무 크면 안 됩니다.");
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new ResponseStatusException(BAD_REQUEST, "sort는 asc 또는 desc여야 합니다.");
        }
        Sort.Direction order = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        // 정렬 필드와 페이지 번호·크기를 조회 조건으로 구성합니다.
        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(new Sort.Order(order, "routineName").ignoreCase(), Sort.Order.asc("routineId")));
        String term = keyword == null ? "" : keyword.trim();

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            Page<ExerciseRoutine> result;
            if (term.isEmpty()) {
                result = exerciseRoutineRepository.findByIsPublicTrueOrMemberId(memberId, pageable);
            } else {
                result = exerciseRoutineRepository.findByRoutineNameContainingIgnoreCaseAndIsPublicTrueOrRoutineNameContainingIgnoreCaseAndMemberId(
                        term, term, memberId, pageable);
            }
            return result.map(this::toDto);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "검색 결과를 조회할 수 없습니다.");
        }
    }

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRoutineRepository exerciseRoutineRepository;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRoutineItemRepository exerciseRoutineItemRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 운동 루틴 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<ExerciseRoutineDto> findAllExerciseRoutines() {
        try {
            List<ExerciseRoutineDto> dtos = new ArrayList<>();
            for (ExerciseRoutine routine : exerciseRoutineRepository.findByIsPublicTrueOrMemberId(userDetailsService.memberId(), Pageable.unpaged()).getContent()) {
                dtos.add(toDto(routine));
            }
            return dtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 목록을 조회할 수 없습니다.");
        }
    }

    // 운동 루틴 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public ExerciseRoutineDto findExerciseRoutineById(Long routineId) {
        if (routineId == null || routineId <= 0) throw new ResponseStatusException(BAD_REQUEST, "routine_id는 양수여야 합니다.");
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            ExerciseRoutine routine = exerciseRoutineRepository.findById(routineId).orElse(null);
            if (routine == null) {
                throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다. routine_id=" + routineId);
            }
            // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
            requireReadable(routine.getMemberId(), routine.getIsPublic());
            return toDto(routine);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴을 조회할 수 없습니다.");
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 운동 루틴을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public ExerciseRoutineDto insertExerciseRoutine(ExerciseRoutineDto dto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (dto == null) throw new ResponseStatusException(BAD_REQUEST, "운동 루틴 정보가 필요합니다.");
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        dto.setMemberId(requestedMember(dto.getMemberId()));
        if (dto.getMemberId() == null || dto.getMemberId() <= 0) throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수인 필수값입니다.");
        if (dto.getRoutineName() == null || dto.getRoutineName().trim().isEmpty()) throw new ResponseStatusException(BAD_REQUEST, "routine_name은 필수입니다.");
        if (dto.getRoutineName().trim().length() > 150) throw new ResponseStatusException(BAD_REQUEST, "routine_name은 150자 이하여야 합니다.");
        if (dto.getDescription() != null && dto.getDescription().trim().length() > 1000) throw new ResponseStatusException(BAD_REQUEST, "description은 1000자 이하여야 합니다.");
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(dto.getMemberId())) throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + dto.getMemberId());
        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        ExerciseRoutine routine = new ExerciseRoutine();
        routine.setMemberId(dto.getMemberId());
        routine.setRoutineName(dto.getRoutineName().trim());
        routine.setDescription(trimToNull(dto.getDescription()));
        routine.setIsPublic(dto.getIsPublic() == null ? false : dto.getIsPublic());
        routine.setCreatedAt(now);
        routine.setUpdatedAt(now);
        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseRoutine savedRoutine = exerciseRoutineRepository.save(routine);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseRoutineRepository.flush();
            return toDto(savedRoutine);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 루틴이 데이터베이스 제약조건과 충돌합니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴을 등록할 수 없습니다.");
        }
    }

    // 기존 운동 루틴을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public ExerciseRoutineDto updateExerciseRoutine(Long routineId, ExerciseRoutineDto dto) {
        if (routineId == null || routineId <= 0) throw new ResponseStatusException(BAD_REQUEST, "routine_id는 양수여야 합니다.");
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseRoutine routine = exerciseRoutineRepository.findById(routineId).orElse(null);
        if (routine == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다. routine_id=" + routineId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(routine.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (dto == null) throw new ResponseStatusException(BAD_REQUEST, "운동 루틴 정보가 필요합니다.");
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        dto.setMemberId(requestedMember(dto.getMemberId()));
        if (dto.getMemberId() == null || dto.getMemberId() <= 0) throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수인 필수값입니다.");
        if (dto.getRoutineName() == null || dto.getRoutineName().trim().isEmpty()) throw new ResponseStatusException(BAD_REQUEST, "routine_name은 필수입니다.");
        if (dto.getRoutineName().trim().length() > 150) throw new ResponseStatusException(BAD_REQUEST, "routine_name은 150자 이하여야 합니다.");
        if (dto.getDescription() != null && dto.getDescription().trim().length() > 1000) throw new ResponseStatusException(BAD_REQUEST, "description은 1000자 이하여야 합니다.");
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(dto.getMemberId())) throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + dto.getMemberId());
        routine.setMemberId(dto.getMemberId());
        routine.setRoutineName(dto.getRoutineName().trim());
        routine.setDescription(trimToNull(dto.getDescription()));
        routine.setIsPublic(dto.getIsPublic() == null ? false : dto.getIsPublic());
        routine.setUpdatedAt(LocalDateTime.now());
        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseRoutine savedRoutine = exerciseRoutineRepository.save(routine);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseRoutineRepository.flush();
            return toDto(savedRoutine);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 루틴이 데이터베이스 제약조건과 충돌합니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴을 수정할 수 없습니다.");
        }
    }

    // 삭제할 운동 루틴의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteExerciseRoutine(Long routineId) {
        if (routineId == null || routineId <= 0) throw new ResponseStatusException(BAD_REQUEST, "routine_id는 양수여야 합니다.");
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!exerciseRoutineRepository.existsById(routineId)) {
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다. routine_id=" + routineId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(exerciseRoutineRepository.findById(routineId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.")).getMemberId());
        try {
            for (ExerciseRoutineItem item : exerciseRoutineItemRepository.findAll()) {
                if (routineId.equals(item.getRoutineId())) {
                    // 해당 삭제 메서드를 호출합니다. 상위 기록은 관련 하위 기록 처리 후 삭제됩니다.
                    exerciseRoutineItemRepository.deleteById(item.getRoutineItemId());
                }
            }
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseRoutineItemRepository.flush();
            exerciseRoutineRepository.deleteById(routineId);
            exerciseRoutineRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 루틴의 연관 데이터를 삭제할 수 없습니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴을 삭제할 수 없습니다.");
        }
    }





    // Entity의 값을 기존 DTO에 옮겨 반환합니다.
    private ExerciseRoutineDto toDto(ExerciseRoutine routine) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        ExerciseRoutineDto dto = new ExerciseRoutineDto();
        dto.setRoutineId(routine.getRoutineId());
        dto.setMemberId(routine.getMemberId());
        dto.setRoutineName(routine.getRoutineName());
        dto.setDescription(routine.getDescription());
        dto.setIsPublic(routine.getIsPublic());
        dto.setCreatedAt(routine.getCreatedAt());
        dto.setUpdatedAt(routine.getUpdatedAt());
        return dto;
    }

    // 문자열의 앞뒤 공백을 제거하고 빈 입력은 null로 정리합니다.
    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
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

    // 공개 항목 또는 본인 항목만 조회할 수 있도록 확인합니다.
    private void requireReadable(Long ownerId, Boolean isPublic) {
        Long currentMemberId = userDetailsService.memberId();
        if (!Boolean.TRUE.equals(isPublic) && !currentMemberId.equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "조회 권한이 없습니다.");
        }
    }
}
