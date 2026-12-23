package min.boot.healthmate.exercise_diaries.service;

import min.boot.healthmate.exercises.entity.Exercise;
import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.exercise_diaries.dto.ExerciseDiaryDto;
import min.boot.healthmate.exercise_diaries.entity.ExerciseDiary;
import min.boot.healthmate.exercise_diaries.repository.ExerciseDiaryRepository;
import min.boot.healthmate.exercises.repository.ExerciseRepository;
import min.boot.healthmate.exercise_set_records.repository.ExerciseSetRecordRepository;
import min.boot.healthmate.exercise_set_records.entity.ExerciseSetRecord;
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

// 운동 기록의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class ExerciseDiaryService {

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseDiaryRepository exerciseDiaryRepository;
    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberRepository memberRepository;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRepository exerciseRepository;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseSetRecordRepository exerciseSetRecordRepository;

    // 현재 회원이 조회할 수 있는 운동 기록 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<ExerciseDiaryDto> findAllExerciseDiaries() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<ExerciseDiary> exerciseDiaries = exerciseDiaryRepository.findByMemberIdOrderByExerciseDateAscStartTimeAsc(userDetailsService.memberId());
            List<ExerciseDiaryDto> exerciseDiaryDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (ExerciseDiary exerciseDiary : exerciseDiaries) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                ExerciseDiaryDto exerciseDiaryDto = new ExerciseDiaryDto();
                exerciseDiaryDto.setExerciseDiaryId(exerciseDiary.getExerciseDiaryId());
                exerciseDiaryDto.setMemberId(exerciseDiary.getMemberId());
                exerciseDiaryDto.setExerciseId(exerciseDiary.getExerciseId());
                exerciseDiaryDto.setExerciseDate(exerciseDiary.getExerciseDate());
                exerciseDiaryDto.setStartTime(exerciseDiary.getStartTime());
                exerciseDiaryDto.setDurationMin(exerciseDiary.getDurationMin());
                exerciseDiaryDto.setBurnedCaloriesKcal(exerciseDiary.getBurnedCaloriesKcal());
                exerciseDiaryDto.setIntensity(exerciseDiary.getIntensity());
                exerciseDiaryDto.setMemo(exerciseDiary.getMemo());
                exerciseDiaryDto.setCreatedAt(exerciseDiary.getCreatedAt());
                exerciseDiaryDto.setUpdatedAt(exerciseDiary.getUpdatedAt());
                exerciseDiaryDtos.add(exerciseDiaryDto);
            }

            return exerciseDiaryDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 기록 목록을 조회할 수 없습니다."
            );
        }
    }

    // 회원 번호를 받아 오늘 날짜의 운동 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<ExerciseDiaryDto> findTodayExerciseDiariesByMemberId(Long memberId) {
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
            List<ExerciseDiary> exerciseDiaries =
                    exerciseDiaryRepository.findByMemberIdAndExerciseDateOrderByStartTimeAsc(memberId, today);
            List<ExerciseDiaryDto> exerciseDiaryDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (ExerciseDiary exerciseDiary : exerciseDiaries) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                ExerciseDiaryDto exerciseDiaryDto = new ExerciseDiaryDto();
                exerciseDiaryDto.setExerciseDiaryId(exerciseDiary.getExerciseDiaryId());
                exerciseDiaryDto.setMemberId(exerciseDiary.getMemberId());
                exerciseDiaryDto.setExerciseId(exerciseDiary.getExerciseId());
                exerciseDiaryDto.setExerciseDate(exerciseDiary.getExerciseDate());
                exerciseDiaryDto.setStartTime(exerciseDiary.getStartTime());
                exerciseDiaryDto.setDurationMin(exerciseDiary.getDurationMin());
                exerciseDiaryDto.setBurnedCaloriesKcal(exerciseDiary.getBurnedCaloriesKcal());
                exerciseDiaryDto.setIntensity(exerciseDiary.getIntensity());
                exerciseDiaryDto.setMemo(exerciseDiary.getMemo());
                exerciseDiaryDto.setCreatedAt(exerciseDiary.getCreatedAt());
                exerciseDiaryDto.setUpdatedAt(exerciseDiary.getUpdatedAt());
                exerciseDiaryDtos.add(exerciseDiaryDto);
            }

            return exerciseDiaryDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "오늘의 운동 기록을 조회할 수 없습니다.");
        }
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 운동 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<ExerciseDiaryDto> findExerciseDiariesByMemberId(Long memberId, LocalDate exerciseDate) {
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
            List<ExerciseDiary> exerciseDiaries =
                    exerciseDate == null
                            ? exerciseDiaryRepository.findByMemberIdOrderByExerciseDateAscStartTimeAsc(memberId)
                            : exerciseDiaryRepository.findByMemberIdAndExerciseDateOrderByStartTimeAsc(memberId, exerciseDate);
            List<ExerciseDiaryDto> exerciseDiaryDtos = new ArrayList<>();

            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (ExerciseDiary exerciseDiary : exerciseDiaries) {
                // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
                ExerciseDiaryDto exerciseDiaryDto = new ExerciseDiaryDto();
                exerciseDiaryDto.setExerciseDiaryId(exerciseDiary.getExerciseDiaryId());
                exerciseDiaryDto.setMemberId(exerciseDiary.getMemberId());
                exerciseDiaryDto.setExerciseId(exerciseDiary.getExerciseId());
                exerciseDiaryDto.setExerciseDate(exerciseDiary.getExerciseDate());
                exerciseDiaryDto.setStartTime(exerciseDiary.getStartTime());
                exerciseDiaryDto.setDurationMin(exerciseDiary.getDurationMin());
                exerciseDiaryDto.setBurnedCaloriesKcal(exerciseDiary.getBurnedCaloriesKcal());
                exerciseDiaryDto.setIntensity(exerciseDiary.getIntensity());
                exerciseDiaryDto.setMemo(exerciseDiary.getMemo());
                exerciseDiaryDto.setCreatedAt(exerciseDiary.getCreatedAt());
                exerciseDiaryDto.setUpdatedAt(exerciseDiary.getUpdatedAt());
                exerciseDiaryDtos.add(exerciseDiaryDto);
            }

            return exerciseDiaryDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 기록을 조회할 수 없습니다.");
        }
    }

    // 운동 기록 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public ExerciseDiaryDto findExerciseDiaryById(Long exerciseDiaryId) {
        if (exerciseDiaryId == null || exerciseDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_diary_id는 양수여야 합니다.");
        }

        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            ExerciseDiary exerciseDiary = exerciseDiaryRepository.findById(exerciseDiaryId).orElse(null);
            if (exerciseDiary == null) {
                throw new ResponseStatusException(NOT_FOUND, "운동 기록을 찾을 수 없습니다. exercise_diary_id=" + exerciseDiaryId);
            }
            // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
            requireOwner(exerciseDiary.getMemberId());

            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            ExerciseDiaryDto exerciseDiaryDto = new ExerciseDiaryDto();
            exerciseDiaryDto.setExerciseDiaryId(exerciseDiary.getExerciseDiaryId());
            exerciseDiaryDto.setMemberId(exerciseDiary.getMemberId());
            exerciseDiaryDto.setExerciseId(exerciseDiary.getExerciseId());
            exerciseDiaryDto.setExerciseDate(exerciseDiary.getExerciseDate());
            exerciseDiaryDto.setStartTime(exerciseDiary.getStartTime());
            exerciseDiaryDto.setDurationMin(exerciseDiary.getDurationMin());
            exerciseDiaryDto.setBurnedCaloriesKcal(exerciseDiary.getBurnedCaloriesKcal());
            exerciseDiaryDto.setIntensity(exerciseDiary.getIntensity());
            exerciseDiaryDto.setMemo(exerciseDiary.getMemo());
            exerciseDiaryDto.setCreatedAt(exerciseDiary.getCreatedAt());
            exerciseDiaryDto.setUpdatedAt(exerciseDiary.getUpdatedAt());
            return exerciseDiaryDto;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 기록 상세 정보를 조회할 수 없습니다."
            );
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 운동 기록을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public ExerciseDiaryDto insertExerciseDiary(ExerciseDiaryDto exerciseDiaryDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (exerciseDiaryDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "운동 기록 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        exerciseDiaryDto.setMemberId(requestedMember(exerciseDiaryDto.getMemberId()));
        if (exerciseDiaryDto.getMemberId() == null || exerciseDiaryDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수인 필수값입니다.");
        }
        if (exerciseDiaryDto.getExerciseId() == null || exerciseDiaryDto.getExerciseId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수인 필수값입니다.");
        }
        if (exerciseDiaryDto.getExerciseDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_date는 필수입니다.");
        }
        if (exerciseDiaryDto.getDurationMin() == null || exerciseDiaryDto.getDurationMin() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "duration_min은 양수인 필수값입니다.");
        }

        BigDecimal burnedCalories = exerciseDiaryDto.getBurnedCaloriesKcal();
        if (burnedCalories != null
                && (burnedCalories.compareTo(BigDecimal.ZERO) < 0
                || burnedCalories.compareTo(new BigDecimal("999999.99")) > 0
                || burnedCalories.scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "burned_calories_kcal은 0 이상 999999.99 이하이고 소수 2자리 이하여야 합니다."
            );
        }

        String intensity = trimToNull(exerciseDiaryDto.getIntensity());
        if (intensity != null
                && !intensity.equals("LOW")
                && !intensity.equals("MODERATE")
                && !intensity.equals("HIGH")) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "intensity는 LOW, MODERATE, HIGH 중 하나여야 합니다."
            );
        }
        if (exerciseDiaryDto.getMemo() != null
                && exerciseDiaryDto.getMemo().trim().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 500자 이하여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(exerciseDiaryDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + exerciseDiaryDto.getMemberId());
        }
        requireExercise(exerciseDiaryDto.getExerciseId());
        if (!exerciseRepository.existsById(exerciseDiaryDto.getExerciseId())) {
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + exerciseDiaryDto.getExerciseId());
        }

        LocalDateTime now = LocalDateTime.now();
        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        ExerciseDiary exerciseDiary = new ExerciseDiary();
        exerciseDiary.setMemberId(exerciseDiaryDto.getMemberId());
        exerciseDiary.setExerciseId(exerciseDiaryDto.getExerciseId());
        exerciseDiary.setExerciseDate(exerciseDiaryDto.getExerciseDate());
        exerciseDiary.setStartTime(exerciseDiaryDto.getStartTime());
        exerciseDiary.setDurationMin(exerciseDiaryDto.getDurationMin());
        exerciseDiary.setBurnedCaloriesKcal(exerciseDiaryDto.getBurnedCaloriesKcal());
        exerciseDiary.setIntensity(trimToNull(exerciseDiaryDto.getIntensity()));
        exerciseDiary.setMemo(trimToNull(exerciseDiaryDto.getMemo()));
        exerciseDiary.setCreatedAt(now);
        exerciseDiary.setUpdatedAt(now);

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseDiary savedExerciseDiary = exerciseDiaryRepository.save(exerciseDiary);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseDiaryRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            ExerciseDiaryDto savedExerciseDiaryDto = new ExerciseDiaryDto();
            savedExerciseDiaryDto.setExerciseDiaryId(savedExerciseDiary.getExerciseDiaryId());
            savedExerciseDiaryDto.setMemberId(savedExerciseDiary.getMemberId());
            savedExerciseDiaryDto.setExerciseId(savedExerciseDiary.getExerciseId());
            savedExerciseDiaryDto.setExerciseDate(savedExerciseDiary.getExerciseDate());
            savedExerciseDiaryDto.setStartTime(savedExerciseDiary.getStartTime());
            savedExerciseDiaryDto.setDurationMin(savedExerciseDiary.getDurationMin());
            savedExerciseDiaryDto.setBurnedCaloriesKcal(savedExerciseDiary.getBurnedCaloriesKcal());
            savedExerciseDiaryDto.setIntensity(savedExerciseDiary.getIntensity());
            savedExerciseDiaryDto.setMemo(savedExerciseDiary.getMemo());
            savedExerciseDiaryDto.setCreatedAt(savedExerciseDiary.getCreatedAt());
            savedExerciseDiaryDto.setUpdatedAt(savedExerciseDiary.getUpdatedAt());
            return savedExerciseDiaryDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "운동 기록 정보가 데이터베이스 제약조건과 충돌합니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 기록을 등록할 수 없습니다."
            );
        }
    }

    // 기존 운동 기록을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public ExerciseDiaryDto updateExerciseDiary(
            Long exerciseDiaryId,
            ExerciseDiaryDto exerciseDiaryDto
    ) {
        if (exerciseDiaryId == null || exerciseDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_diary_id는 양수여야 합니다.");
        }

        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseDiary exerciseDiary = exerciseDiaryRepository.findById(exerciseDiaryId).orElse(null);
        if (exerciseDiary == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 기록을 찾을 수 없습니다. exercise_diary_id=" + exerciseDiaryId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(exerciseDiary.getMemberId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (exerciseDiaryDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "운동 기록 정보가 필요합니다.");
        }
        // 입력받은 회원 번호를 세션 회원 번호와 비교합니다.
        exerciseDiaryDto.setMemberId(requestedMember(exerciseDiaryDto.getMemberId()));
        if (exerciseDiaryDto.getMemberId() == null || exerciseDiaryDto.getMemberId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "member_id는 양수인 필수값입니다.");
        }
        if (exerciseDiaryDto.getExerciseId() == null || exerciseDiaryDto.getExerciseId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_id는 양수인 필수값입니다.");
        }
        if (exerciseDiaryDto.getExerciseDate() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_date는 필수입니다.");
        }
        if (exerciseDiaryDto.getDurationMin() == null || exerciseDiaryDto.getDurationMin() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "duration_min은 양수인 필수값입니다.");
        }

        BigDecimal burnedCalories = exerciseDiaryDto.getBurnedCaloriesKcal();
        if (burnedCalories != null
                && (burnedCalories.compareTo(BigDecimal.ZERO) < 0
                || burnedCalories.compareTo(new BigDecimal("999999.99")) > 0
                || burnedCalories.scale() > 2)) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "burned_calories_kcal은 0 이상 999999.99 이하이고 소수 2자리 이하여야 합니다."
            );
        }

        String intensity = trimToNull(exerciseDiaryDto.getIntensity());
        if (intensity != null
                && !intensity.equals("LOW")
                && !intensity.equals("MODERATE")
                && !intensity.equals("HIGH")) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "intensity는 LOW, MODERATE, HIGH 중 하나여야 합니다."
            );
        }
        if (exerciseDiaryDto.getMemo() != null
                && exerciseDiaryDto.getMemo().trim().length() > 500) {
            throw new ResponseStatusException(BAD_REQUEST, "memo는 500자 이하여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!memberRepository.existsById(exerciseDiaryDto.getMemberId())) {
            throw new ResponseStatusException(NOT_FOUND, "회원을 찾을 수 없습니다. member_id=" + exerciseDiaryDto.getMemberId());
        }
        requireExercise(exerciseDiaryDto.getExerciseId());
        if (!exerciseRepository.existsById(exerciseDiaryDto.getExerciseId())) {
            throw new ResponseStatusException(NOT_FOUND, "운동 종류를 찾을 수 없습니다. exercise_id=" + exerciseDiaryDto.getExerciseId());
        }

        exerciseDiary.setMemberId(exerciseDiaryDto.getMemberId());
        exerciseDiary.setExerciseId(exerciseDiaryDto.getExerciseId());
        exerciseDiary.setExerciseDate(exerciseDiaryDto.getExerciseDate());
        exerciseDiary.setStartTime(exerciseDiaryDto.getStartTime());
        exerciseDiary.setDurationMin(exerciseDiaryDto.getDurationMin());
        exerciseDiary.setBurnedCaloriesKcal(exerciseDiaryDto.getBurnedCaloriesKcal());
        exerciseDiary.setIntensity(trimToNull(exerciseDiaryDto.getIntensity()));
        exerciseDiary.setMemo(trimToNull(exerciseDiaryDto.getMemo()));
        exerciseDiary.setUpdatedAt(LocalDateTime.now());

        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseDiary savedExerciseDiary = exerciseDiaryRepository.save(exerciseDiary);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseDiaryRepository.flush();
            // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
            ExerciseDiaryDto savedExerciseDiaryDto = new ExerciseDiaryDto();
            savedExerciseDiaryDto.setExerciseDiaryId(savedExerciseDiary.getExerciseDiaryId());
            savedExerciseDiaryDto.setMemberId(savedExerciseDiary.getMemberId());
            savedExerciseDiaryDto.setExerciseId(savedExerciseDiary.getExerciseId());
            savedExerciseDiaryDto.setExerciseDate(savedExerciseDiary.getExerciseDate());
            savedExerciseDiaryDto.setStartTime(savedExerciseDiary.getStartTime());
            savedExerciseDiaryDto.setDurationMin(savedExerciseDiary.getDurationMin());
            savedExerciseDiaryDto.setBurnedCaloriesKcal(savedExerciseDiary.getBurnedCaloriesKcal());
            savedExerciseDiaryDto.setIntensity(savedExerciseDiary.getIntensity());
            savedExerciseDiaryDto.setMemo(savedExerciseDiary.getMemo());
            savedExerciseDiaryDto.setCreatedAt(savedExerciseDiary.getCreatedAt());
            savedExerciseDiaryDto.setUpdatedAt(savedExerciseDiary.getUpdatedAt());
            return savedExerciseDiaryDto;
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "운동 기록 정보가 데이터베이스 제약조건과 충돌합니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 기록을 수정할 수 없습니다."
            );
        }
    }

    // 삭제할 운동 기록의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteExerciseDiary(Long exerciseDiaryId) {
        if (exerciseDiaryId == null || exerciseDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_diary_id는 양수여야 합니다.");
        }

        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!exerciseDiaryRepository.existsById(exerciseDiaryId)) {
            throw new ResponseStatusException(NOT_FOUND, "운동 기록을 찾을 수 없습니다. exercise_diary_id=" + exerciseDiaryId);
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(exerciseDiaryRepository.findById(exerciseDiaryId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "기록을 찾을 수 없습니다.")).getMemberId());

        try {
            for (ExerciseSetRecord record : exerciseSetRecordRepository.findAll()) {
                if (exerciseDiaryId.equals(record.getExerciseDiaryId())) {
                    // 해당 삭제 메서드를 호출합니다. 상위 기록은 관련 하위 기록 처리 후 삭제됩니다.
                    exerciseSetRecordRepository.deleteById(record.getExerciseSetRecordId());
                }
            }
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseSetRecordRepository.flush();
            exerciseDiaryRepository.deleteById(exerciseDiaryId);
            exerciseDiaryRepository.flush();
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "운동 기록의 연관 데이터를 삭제할 수 없습니다."
            );
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(
                    INTERNAL_SERVER_ERROR,
                    "운동 기록을 삭제할 수 없습니다."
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
}
