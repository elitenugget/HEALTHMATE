package min.boot.healthmate.exercises.service;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.exercises.dto.ExerciseDto;
import min.boot.healthmate.exercises.entity.Exercise;
import min.boot.healthmate.exercises.repository.ExerciseRepository;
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

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

// 운동 종류의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class ExerciseService {

    // 운동 종류의 허용된 조회 범위에 검색·정렬·페이징 조건을 적용합니다.
    @Transactional(readOnly = true)
    public Page<ExerciseDto> searchExercises(Long memberId, String keyword, String direction, int page, int size) {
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
                Sort.by(new Sort.Order(order, "exerciseName").ignoreCase(), Sort.Order.asc("exerciseId")));
        String term = keyword == null ? "" : keyword.trim();

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!memberRepository.existsById(memberId)) {
                throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다.");
            }
            Page<Exercise> result;
            if (term.isEmpty()) {
                result = exerciseRepository.findByIsPublicTrueOrCreatedByMemberId(memberId, pageable);
            } else {
                result = exerciseRepository.findByExerciseNameContainingIgnoreCaseAndIsPublicTrueOrExerciseNameContainingIgnoreCaseAndCreatedByMemberId(
                        term, term, memberId, pageable);
            }
            return result.map(this::toSearchDto);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "검색 결과를 조회할 수 없습니다.");
        }
    }

    // 검색 결과에 포함할 Entity 값을 DTO에 옮깁니다.
    private ExerciseDto toSearchDto(Exercise exercise) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        ExerciseDto exerciseDto = new ExerciseDto();
        exerciseDto.setExerciseId(exercise.getExerciseId());
        exerciseDto.setExerciseName(exercise.getExerciseName());
        exerciseDto.setExerciseCategory(exercise.getExerciseCategory());
        exerciseDto.setMetValue(exercise.getMetValue());
        exerciseDto.setDefaultDurationMin(exercise.getDefaultDurationMin());
        exerciseDto.setDescription(exercise.getDescription());
        exerciseDto.setIsPublic(exercise.getIsPublic());
        exerciseDto.setCreatedByMemberId(exercise.getCreatedByMemberId());
        exerciseDto.setCreatedAt(exercise.getCreatedAt());
        exerciseDto.setUpdatedAt(exercise.getUpdatedAt());
        return exerciseDto;
    }


    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRepository exerciseRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;

    // 현재 회원이 조회할 수 있는 운동 종류 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<ExerciseDto> findAllExercises() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<Exercise> exercises = exerciseRepository.findByIsPublicTrueOrCreatedByMemberId(userDetailsService.memberId(), Pageable.unpaged()).getContent();
            List<ExerciseDto> exerciseDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (Exercise exercise : exercises) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                ExerciseDto exerciseDto = new ExerciseDto();
                exerciseDto.setExerciseId(exercise.getExerciseId());
                exerciseDto.setExerciseName(exercise.getExerciseName());
                exerciseDto.setExerciseCategory(exercise.getExerciseCategory());
                exerciseDto.setMetValue(exercise.getMetValue());
                exerciseDto.setDefaultDurationMin(exercise.getDefaultDurationMin());
                exerciseDto.setDescription(exercise.getDescription());
                exerciseDto.setIsPublic(exercise.getIsPublic());
                exerciseDto.setCreatedByMemberId(exercise.getCreatedByMemberId());
                exerciseDto.setCreatedAt(exercise.getCreatedAt());
                exerciseDto.setUpdatedAt(exercise.getUpdatedAt());
                exerciseDtos.add(exerciseDto);
            }

            return exerciseDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 종류 목록을 조회할 수 없습니다."
            );
        }
    }

    // 운동 종류 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public ExerciseDto findExerciseById(Long exerciseId) {
        if (exerciseId == null || exerciseId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            Exercise exercise = exerciseRepository.findById(exerciseId).orElse(null);
            if (exercise == null) {
                throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + exerciseId);
            }
            // 공개 또는 본인 데이터인지 확인해 다른 회원의 비공개 기록을 보호합니다.
            requireReadable(exercise.getCreatedByMemberId(), exercise.getIsPublic());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            ExerciseDto exerciseDto = new ExerciseDto();
            exerciseDto.setExerciseId(exercise.getExerciseId());
            exerciseDto.setExerciseName(exercise.getExerciseName());
            exerciseDto.setExerciseCategory(exercise.getExerciseCategory());
            exerciseDto.setMetValue(exercise.getMetValue());
            exerciseDto.setDefaultDurationMin(exercise.getDefaultDurationMin());
            exerciseDto.setDescription(exercise.getDescription());
            exerciseDto.setIsPublic(exercise.getIsPublic());
            exerciseDto.setCreatedByMemberId(exercise.getCreatedByMemberId());
            exerciseDto.setCreatedAt(exercise.getCreatedAt());
            exerciseDto.setUpdatedAt(exercise.getUpdatedAt());
            return exerciseDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 종류 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 운동 종류을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public ExerciseDto insertExercise(ExerciseDto exerciseDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (exerciseDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "운동 종류 정보가 필요합니다.");
        }
        exerciseDto.setCreatedByMemberId(creator(exerciseDto.getCreatedByMemberId()));
        if (exerciseDto.getExerciseName() == null
                || exerciseDto.getExerciseName().trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_name은 필수입니다.");
        }
        if (exerciseDto.getExerciseName().trim().length() > 150) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_name은 150자 이하여야 합니다.");
        }
        if (exerciseDto.getExerciseCategory() == null
                || exerciseDto.getExerciseCategory().trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_category는 필수입니다.");
        }

        String category = exerciseDto.getExerciseCategory().trim();
        if (!category.equals("CARDIO")
                && !category.equals("STRENGTH")
                && !category.equals("FLEXIBILITY")) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "exercise_category는 CARDIO, STRENGTH, FLEXIBILITY 중 하나여야 합니다."
            );
        }

        BigDecimal metValue = exerciseDto.getMetValue();
        if (metValue != null
                && (metValue.compareTo(BigDecimal.ZERO) < 0
                || metValue.compareTo(new BigDecimal("999.99")) > 0
                || metValue.scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "met_value는 0 이상 999.99 이하이고 소수 2자리 이하여야 합니다."
            );
        }
        if (exerciseDto.getDefaultDurationMin() != null
                && exerciseDto.getDefaultDurationMin() <= 0) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "default_duration_min은 양수여야 합니다."
            );
        }
        if (exerciseDto.getDescription() != null
                && exerciseDto.getDescription().trim().length() > 1000) {
            throw new ResponseStatusException(BAD_REQUEST, "description은 1000자 이하여야 합니다.");
        }
        if (exerciseDto.getCreatedByMemberId() != null
                && exerciseDto.getCreatedByMemberId() <= 0) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "created_by_member_id는 양수여야 합니다."
            );
        }

        if (exerciseDto.getCreatedByMemberId() != null && !memberRepository.existsById(exerciseDto.getCreatedByMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. created_by_member_id=" + exerciseDto.getCreatedByMemberId());
        }

        Boolean isPublic = exerciseDto.getIsPublic();
        if (isPublic == null) {
            isPublic = true;
        }
        if (exerciseDto.getCreatedByMemberId() == null && !isPublic) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "작성 회원이 없는 기본 운동은 공개 상태여야 합니다."
            );
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        Exercise exercise = new Exercise();
        exercise.setExerciseName(exerciseDto.getExerciseName().trim());
        exercise.setExerciseCategory(exerciseDto.getExerciseCategory().trim());
        exercise.setMetValue(exerciseDto.getMetValue());
        exercise.setDefaultDurationMin(exerciseDto.getDefaultDurationMin());
        exercise.setDescription(trimToNull(exerciseDto.getDescription()));
        exercise.setIsPublic(isPublic);
        exercise.setCreatedByMemberId(exerciseDto.getCreatedByMemberId());
        exercise.setCreatedAt(now);
        exercise.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Exercise savedExercise = exerciseRepository.save(exercise);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            ExerciseDto savedExerciseDto = new ExerciseDto();
            savedExerciseDto.setExerciseId(savedExercise.getExerciseId());
            savedExerciseDto.setExerciseName(savedExercise.getExerciseName());
            savedExerciseDto.setExerciseCategory(savedExercise.getExerciseCategory());
            savedExerciseDto.setMetValue(savedExercise.getMetValue());
            savedExerciseDto.setDefaultDurationMin(savedExercise.getDefaultDurationMin());
            savedExerciseDto.setDescription(savedExercise.getDescription());
            savedExerciseDto.setIsPublic(savedExercise.getIsPublic());
            savedExerciseDto.setCreatedByMemberId(savedExercise.getCreatedByMemberId());
            savedExerciseDto.setCreatedAt(savedExercise.getCreatedAt());
            savedExerciseDto.setUpdatedAt(savedExercise.getUpdatedAt());
            return savedExerciseDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "운동 종류 정보가 데이터베이스 제약조건과 충돌합니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 종류를 등록할 수 없습니다."
            );
        }
    }

    // 기존 운동 종류을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public ExerciseDto updateExercise(Long exerciseId, ExerciseDto exerciseDto) {
        if (exerciseId == null || exerciseId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Exercise exercise = exerciseRepository.findById(exerciseId).orElse(null);
        if (exercise == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + exerciseId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(exercise.getCreatedByMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (exerciseDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "운동 종류 정보가 필요합니다.");
        }
        exerciseDto.setCreatedByMemberId(creator(exerciseDto.getCreatedByMemberId()));
        if (exerciseDto.getExerciseName() == null
                || exerciseDto.getExerciseName().trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_name은 필수입니다.");
        }
        if (exerciseDto.getExerciseName().trim().length() > 150) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_name은 150자 이하여야 합니다.");
        }
        if (exerciseDto.getExerciseCategory() == null
                || exerciseDto.getExerciseCategory().trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_category는 필수입니다.");
        }

        String category = exerciseDto.getExerciseCategory().trim();
        if (!category.equals("CARDIO")
                && !category.equals("STRENGTH")
                && !category.equals("FLEXIBILITY")) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "exercise_category는 CARDIO, STRENGTH, FLEXIBILITY 중 하나여야 합니다."
            );
        }

        BigDecimal metValue = exerciseDto.getMetValue();
        if (metValue != null
                && (metValue.compareTo(BigDecimal.ZERO) < 0
                || metValue.compareTo(new BigDecimal("999.99")) > 0
                || metValue.scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "met_value는 0 이상 999.99 이하이고 소수 2자리 이하여야 합니다."
            );
        }
        if (exerciseDto.getDefaultDurationMin() != null
                && exerciseDto.getDefaultDurationMin() <= 0) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "default_duration_min은 양수여야 합니다."
            );
        }
        if (exerciseDto.getDescription() != null
                && exerciseDto.getDescription().trim().length() > 1000) {
            throw new ResponseStatusException(BAD_REQUEST, "description은 1000자 이하여야 합니다.");
        }
        if (exerciseDto.getCreatedByMemberId() != null
                && exerciseDto.getCreatedByMemberId() <= 0) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "created_by_member_id는 양수여야 합니다."
            );
        }
        if (exerciseDto.getCreatedByMemberId() != null && !memberRepository.existsById(exerciseDto.getCreatedByMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. created_by_member_id=" + exerciseDto.getCreatedByMemberId());
        }

        Boolean isPublic = exerciseDto.getIsPublic();
        if (isPublic == null) {
            isPublic = true;
        }
        if (exerciseDto.getCreatedByMemberId() == null && !isPublic) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "작성 회원이 없는 기본 운동은 공개 상태여야 합니다."
            );
        }

        exercise.setExerciseName(exerciseDto.getExerciseName().trim());
        exercise.setExerciseCategory(exerciseDto.getExerciseCategory().trim());
        exercise.setMetValue(exerciseDto.getMetValue());
        exercise.setDefaultDurationMin(exerciseDto.getDefaultDurationMin());
        exercise.setDescription(trimToNull(exerciseDto.getDescription()));
        exercise.setIsPublic(isPublic);
        exercise.setCreatedByMemberId(exerciseDto.getCreatedByMemberId());
        exercise.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            Exercise savedExercise = exerciseRepository.save(exercise);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            ExerciseDto savedExerciseDto = new ExerciseDto();
            savedExerciseDto.setExerciseId(savedExercise.getExerciseId());
            savedExerciseDto.setExerciseName(savedExercise.getExerciseName());
            savedExerciseDto.setExerciseCategory(savedExercise.getExerciseCategory());
            savedExerciseDto.setMetValue(savedExercise.getMetValue());
            savedExerciseDto.setDefaultDurationMin(savedExercise.getDefaultDurationMin());
            savedExerciseDto.setDescription(savedExercise.getDescription());
            savedExerciseDto.setIsPublic(savedExercise.getIsPublic());
            savedExerciseDto.setCreatedByMemberId(savedExercise.getCreatedByMemberId());
            savedExerciseDto.setCreatedAt(savedExercise.getCreatedAt());
            savedExerciseDto.setUpdatedAt(savedExercise.getUpdatedAt());
            return savedExerciseDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "운동 종류 정보가 데이터베이스 제약조건과 충돌합니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 종류를 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 운동 종류의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteExercise(Long exerciseId) {
        if (exerciseId == null || exerciseId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!exerciseRepository.existsById(exerciseId)) {
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + exerciseId);
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        Exercise exercise = exerciseRepository.findById(exerciseId).orElse(null);
        if (exercise == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + exerciseId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(exercise.getCreatedByMemberId());
        if (exercise.getCreatedByMemberId() == null) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "개발자 기본 제공 운동은 삭제할 수 없습니다."
            );
        }

        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            exerciseRepository.deleteById(exerciseId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "운동 기록 또는 운동 루틴에서 사용 중인 운동은 삭제할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 종류를 삭제할 수 없습니다."
            );
        }
    }




    // 문자열의 앞뒤 공백을 제거하고 빈 입력은 null로 정리합니다.
    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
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

    // 등록자 번호가 전달되면 본인인지 검사하고, 생략되면 로그인 회원 번호를 사용합니다.
    private Long creator(Long requestedId) {
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        if (requestedId != null) return requestedMember(requestedId);
        return userDetailsService.memberId();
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
