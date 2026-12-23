package min.boot.healthmate.exercise_routine_items.service;

import min.boot.healthmate.exercises.entity.Exercise;
import min.boot.healthmate.exercise_routines.entity.ExerciseRoutine;
import org.springframework.data.domain.Pageable;
import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.exercise_routine_items.dto.ExerciseRoutineItemDto;
import min.boot.healthmate.exercise_routine_items.entity.ExerciseRoutineItem;
import min.boot.healthmate.exercise_routine_items.repository.ExerciseRoutineItemRepository;
import min.boot.healthmate.exercise_routines.repository.ExerciseRoutineRepository;
import min.boot.healthmate.exercises.repository.ExerciseRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

// 루틴 구성 운동의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class ExerciseRoutineItemService {
    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRoutineItemRepository itemRepository;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRoutineRepository routineRepository;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRepository exerciseRepository;

    // 현재 회원이 조회할 수 있는 루틴 구성 운동 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<ExerciseRoutineItemDto> findAllExerciseRoutineItems() {
        try {
            List<ExerciseRoutineItemDto> dtos = new ArrayList<>();
            for (ExerciseRoutineItem item : itemRepository.findByRoutineIdIn(routineIds())) {
                dtos.add(toDto(item));
            }
            return dtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 구성 목록을 조회할 수 없습니다.");
        }
    }

    // 상위 기록 번호에 속한 루틴 구성 운동을 조회합니다.
    @Transactional(readOnly = true)
    public List<ExerciseRoutineItemDto> findExerciseRoutineItemsByRoutineId(Long routineId) {
        if (routineId == null || routineId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "routine_id는 양수여야 합니다.");
        }
        requireRoutine(routineId, false);

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!routineRepository.existsById(routineId)) {
                throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다. routine_id=" + routineId);
            }

            List<ExerciseRoutineItemDto> items = new ArrayList<>();
            for (ExerciseRoutineItem item : itemRepository.findByRoutineIdOrderByDisplayOrderAsc(routineId)) {
                items.add(toDto(item));
            }
            return items;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 구성 목록을 조회할 수 없습니다.");
        }
    }

    // 루틴 구성 운동 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public ExerciseRoutineItemDto findExerciseRoutineItemById(Long itemId) {
        if (itemId == null || itemId <= 0) throw new ResponseStatusException(BAD_REQUEST, "routine_item_id는 양수여야 합니다.");
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            ExerciseRoutineItem item = itemRepository.findById(itemId).orElse(null);
            if (item == null) {
                throw new ResponseStatusException(NOT_FOUND, "운동 루틴 구성을 찾을 수 없습니다. routine_item_id=" + itemId);
            }
            requireRoutine(item.getRoutineId(), false);
            return toDto(item);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 구성을 조회할 수 없습니다.");
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 루틴 구성 운동을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public ExerciseRoutineItemDto insertExerciseRoutineItem(ExerciseRoutineItemDto dto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (dto == null) throw new ResponseStatusException(BAD_REQUEST, "운동 루틴 구성 정보가 필요합니다.");
        if (dto.getRoutineId() == null || dto.getRoutineId() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "routine_id는 양수인 필수값입니다.");
        if (dto.getExerciseId() == null || dto.getExerciseId() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수인 필수값입니다.");
        if (dto.getDisplayOrder() == null || dto.getDisplayOrder() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "display_order는 양수인 필수값입니다.");
        if (dto.getTargetSets() != null && dto.getTargetSets() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "target_sets" + "은 양수여야 합니다.");
        if (dto.getTargetRepetitions() != null && dto.getTargetRepetitions() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "target_repetitions" + "은 양수여야 합니다.");
        if (dto.getTargetDurationMin() != null && dto.getTargetDurationMin() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "target_duration_min" + "은 양수여야 합니다.");
        BigDecimal weight = dto.getTargetWeightKg();
        if (weight != null && (weight.compareTo(BigDecimal.ZERO) < 0
                || weight.compareTo(new BigDecimal("9999.99")) > 0 || weight.scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "target_weight_kg는 0 이상 9999.99 이하이고 소수 2자리 이하여야 합니다.");
        }

        requireRoutine(dto.getRoutineId(), true);
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!routineRepository.existsById(dto.getRoutineId()))
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다. routine_id=" + dto.getRoutineId());

        requireExercise(dto.getExerciseId());
        if (!exerciseRepository.existsById(dto.getExerciseId()))
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + dto.getExerciseId());
        if (itemRepository.existsByRoutineIdAndDisplayOrder(dto.getRoutineId(), dto.getDisplayOrder())) {
            throw new ResponseStatusException(CONFLICT, "같은 루틴에 동일한 표시 순서가 존재합니다.");
        }
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        ExerciseRoutineItem item = new ExerciseRoutineItem();
        copyToEntity(dto, item);
        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseRoutineItem savedItem = itemRepository.save(item);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            itemRepository.flush();
            return toDto(savedItem);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 루틴 구성이 데이터베이스 제약조건과 충돌합니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 구성을 등록할 수 없습니다.");
        }
    }

    // 기존 루틴 구성 운동을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public ExerciseRoutineItemDto updateExerciseRoutineItem(Long itemId, ExerciseRoutineItemDto dto) {
        if (itemId == null || itemId <= 0) throw new ResponseStatusException(BAD_REQUEST, "routine_item_id는 양수여야 합니다.");
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseRoutineItem item = itemRepository.findById(itemId).orElse(null);
        if (item == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴 구성을 찾을 수 없습니다. routine_item_id=" + itemId);
        }
        requireRoutine(item.getRoutineId(), true);
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (dto == null) throw new ResponseStatusException(BAD_REQUEST, "운동 루틴 구성 정보가 필요합니다.");
        if (dto.getRoutineId() == null || dto.getRoutineId() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "routine_id는 양수인 필수값입니다.");
        if (dto.getExerciseId() == null || dto.getExerciseId() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수인 필수값입니다.");
        if (dto.getDisplayOrder() == null || dto.getDisplayOrder() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "display_order는 양수인 필수값입니다.");
        if (dto.getTargetSets() != null && dto.getTargetSets() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "target_sets" + "은 양수여야 합니다.");
        if (dto.getTargetRepetitions() != null && dto.getTargetRepetitions() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "target_repetitions" + "은 양수여야 합니다.");
        if (dto.getTargetDurationMin() != null && dto.getTargetDurationMin() <= 0)
            throw new ResponseStatusException(BAD_REQUEST, "target_duration_min" + "은 양수여야 합니다.");
        BigDecimal weight = dto.getTargetWeightKg();
        if (weight != null && (weight.compareTo(BigDecimal.ZERO) < 0
                || weight.compareTo(new BigDecimal("9999.99")) > 0 || weight.scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "target_weight_kg는 0 이상 9999.99 이하이고 소수 2자리 이하여야 합니다.");
        }

        requireRoutine(dto.getRoutineId(), true);
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!routineRepository.existsById(dto.getRoutineId()))
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다. routine_id=" + dto.getRoutineId());

        requireExercise(dto.getExerciseId());
        if (!exerciseRepository.existsById(dto.getExerciseId()))
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + dto.getExerciseId());
        if (itemRepository.existsByRoutineIdAndDisplayOrderAndRoutineItemIdNot(
                dto.getRoutineId(), dto.getDisplayOrder(), itemId)) {
            throw new ResponseStatusException(CONFLICT, "같은 루틴에 동일한 표시 순서가 존재합니다.");
        }
        copyToEntity(dto, item);
        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseRoutineItem savedItem = itemRepository.save(item);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            itemRepository.flush();
            return toDto(savedItem);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 루틴 구성이 데이터베이스 제약조건과 충돌합니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 구성을 수정할 수 없습니다.");
        }
    }

    // 삭제할 루틴 구성 운동의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteExerciseRoutineItem(Long itemId) {
        if (itemId == null || itemId <= 0) throw new ResponseStatusException(BAD_REQUEST, "routine_item_id는 양수여야 합니다.");
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!itemRepository.existsById(itemId)) {
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴 구성을 찾을 수 없습니다. routine_item_id=" + itemId);
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseRoutineItem item = itemRepository.findById(itemId).orElse(null);
        if (item == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴 구성을 찾을 수 없습니다. routine_item_id=" + itemId);
        }
        requireRoutine(item.getRoutineId(), true);
        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            itemRepository.deleteById(itemId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            itemRepository.flush();
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 루틴 구성을 삭제할 수 없습니다.");
        }
    }


    private void copyToEntity(ExerciseRoutineItemDto dto, ExerciseRoutineItem item) {
        item.setRoutineId(dto.getRoutineId());
        item.setExerciseId(dto.getExerciseId());
        item.setDisplayOrder(dto.getDisplayOrder());
        item.setTargetSets(dto.getTargetSets());
        item.setTargetRepetitions(dto.getTargetRepetitions());
        item.setTargetDurationMin(dto.getTargetDurationMin());
        item.setTargetWeightKg(dto.getTargetWeightKg());
    }

    // Entity의 값을 기존 DTO에 옮겨 반환합니다.
    private ExerciseRoutineItemDto toDto(ExerciseRoutineItem item) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        ExerciseRoutineItemDto dto = new ExerciseRoutineItemDto();
        dto.setRoutineItemId(item.getRoutineItemId());
        dto.setRoutineId(item.getRoutineId());
        dto.setExerciseId(item.getExerciseId());
        dto.setDisplayOrder(item.getDisplayOrder());
        dto.setTargetSets(item.getTargetSets());
        dto.setTargetRepetitions(item.getTargetRepetitions());
        dto.setTargetDurationMin(item.getTargetDurationMin());
        dto.setTargetWeightKg(item.getTargetWeightKg());
        return dto;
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

    // 운동 종류의 존재 여부와 접근 가능한 공개 범위를 확인합니다.
    private void requireExercise(Long exerciseId) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Exercise exercise = exerciseRepository.findById(exerciseId).orElse(null);
        if (exercise == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동을 찾을 수 없습니다.");
        }
        // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
        requireReadable(exercise.getCreatedByMemberId(), exercise.getIsPublic());
    }

    // 상위 루틴을 조회할 수 있는지 확인하고, 변경 시에는 본인 소유인지 확인합니다.
    private void requireRoutine(Long routineId, boolean write) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseRoutine routine = routineRepository.findById(routineId).orElse(null);
        if (routine == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 루틴을 찾을 수 없습니다.");
        }
        if (write) requireOwner(routine.getMemberId());
        else requireReadable(routine.getMemberId(), routine.getIsPublic());
    }

    // 조회 가능한 공개 및 본인 루틴의 번호 목록을 만듭니다.
    private List<Long> routineIds() {
        List<Long> ids = new ArrayList<>();
        for (ExerciseRoutine routine : routineRepository.findByIsPublicTrueOrMemberId(userDetailsService.memberId(), Pageable.unpaged())) {
            ids.add(routine.getRoutineId());
        }
        return ids;
    }
}
