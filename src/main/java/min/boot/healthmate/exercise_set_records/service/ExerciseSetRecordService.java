package min.boot.healthmate.exercise_set_records.service;

import min.boot.healthmate.exercise_diaries.entity.ExerciseDiary;
import static org.springframework.http.HttpStatus.FORBIDDEN;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.security.CustomUserDetailsService;
import min.boot.healthmate.exercise_diaries.repository.ExerciseDiaryRepository;
import min.boot.healthmate.exercise_set_records.dto.ExerciseSetRecordDto;
import min.boot.healthmate.exercise_set_records.entity.ExerciseSetRecord;
import min.boot.healthmate.exercise_set_records.repository.ExerciseSetRecordRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

// 운동 세트 기록의 조회·등록·수정·삭제와 입력값 및 권한 검증을 처리합니다.
@Service
@RequiredArgsConstructor
public class ExerciseSetRecordService {

    // 현재 로그인 회원의 세션 식별 정보를 확인하는 객체입니다.
    private final CustomUserDetailsService userDetailsService;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseSetRecordRepository exerciseSetRecordRepository;
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseDiaryRepository exerciseDiaryRepository;

    // 현재 회원이 조회할 수 있는 운동 세트 기록 목록을 조회하여 DTO로 전달합니다.
    @Transactional(readOnly = true)
    public List<ExerciseSetRecordDto> findAllExerciseSetRecords() {
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            List<ExerciseSetRecord> records = exerciseSetRecordRepository.findByExerciseDiaryIdIn(exerciseDiaryIds());
            List<ExerciseSetRecordDto> recordDtos = new ArrayList<>();
            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (ExerciseSetRecord record : records) {
                recordDtos.add(toDto(record));
            }
            return recordDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 세트 기록 목록을 조회할 수 없습니다.");
        }
    }

    // 상위 기록 번호에 속한 운동 세트 기록을 조회합니다.
    @Transactional(readOnly = true)
    public List<ExerciseSetRecordDto> findExerciseSetRecordsByDiaryId(Long exerciseDiaryId) {
        if (exerciseDiaryId == null || exerciseDiaryId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_diary_id는 양수여야 합니다.");
        }
        requireExerciseDiary(exerciseDiaryId);

        try {
            // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
            if (!exerciseDiaryRepository.existsById(exerciseDiaryId)) {
                throw new ResponseStatusException(NOT_FOUND, "운동 기록을 찾을 수 없습니다.");
            }
            List<ExerciseSetRecord> records =
                    exerciseSetRecordRepository.findByExerciseDiaryIdOrderBySetNumberAsc(exerciseDiaryId);
            List<ExerciseSetRecordDto> recordDtos = new ArrayList<>();
            // 조회된 Entity를 하나씩 DTO로 변환하여 결과 목록을 만듭니다.
            for (ExerciseSetRecord record : records) {
                recordDtos.add(toDto(record));
            }
            return recordDtos;
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 세트 기록 목록을 조회할 수 없습니다.");
        }
    }

    // 운동 세트 기록 번호로 상세 데이터를 조회합니다.
    @Transactional(readOnly = true)
    public ExerciseSetRecordDto findExerciseSetRecordById(Long recordId) {
        if (recordId == null || recordId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_set_record_id는 양수여야 합니다.");
        }
        try {
            // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
            ExerciseSetRecord record = exerciseSetRecordRepository.findById(recordId).orElse(null);
            if (record == null) {
                throw new ResponseStatusException(NOT_FOUND, "운동 세트 기록을 찾을 수 없습니다. exercise_set_record_id=" + recordId);
            }
            requireExerciseDiary(record.getExerciseDiaryId());
            return toDto(record);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 세트 기록을 조회할 수 없습니다.");
        }
    }

    // 등록에 필요한 입력값과 권한을 검사하고 운동 세트 기록을 저장한 뒤 DTO로 반환합니다.
    @Transactional
    public ExerciseSetRecordDto insertExerciseSetRecord(ExerciseSetRecordDto recordDto) {
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (recordDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "운동 세트 기록 정보가 필요합니다.");
        }
        if (recordDto.getExerciseDiaryId() == null || recordDto.getExerciseDiaryId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_diary_id는 양수인 필수값입니다.");
        }
        if (recordDto.getSetNumber() == null || recordDto.getSetNumber() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "set_number는 양수인 필수값입니다.");
        }
        if (recordDto.getRepetitions() == null || recordDto.getRepetitions() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "repetitions는 양수인 필수값입니다.");
        }
        BigDecimal weight = recordDto.getWeightKg();
        if (weight != null && (weight.compareTo(BigDecimal.ZERO) < 0
                || weight.compareTo(new BigDecimal("9999.99")) > 0 || weight.scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "weight_kg는 0 이상 9999.99 이하이고 소수 2자리 이하여야 합니다.");
        }
        if (recordDto.getRestSeconds() != null && recordDto.getRestSeconds() < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "rest_seconds는 0 이상이어야 합니다.");
        }

        requireExerciseDiary(recordDto.getExerciseDiaryId());
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!exerciseDiaryRepository.existsById(recordDto.getExerciseDiaryId())) {
            throw new ResponseStatusException(
                    NOT_FOUND,
                    "운동 기록을 찾을 수 없습니다. exercise_diary_id=" + recordDto.getExerciseDiaryId()
            );
        }
        if (exerciseSetRecordRepository.existsByExerciseDiaryIdAndSetNumber(
                recordDto.getExerciseDiaryId(), recordDto.getSetNumber())) {
            throw new ResponseStatusException(CONFLICT, "같은 운동 기록에 동일한 세트 번호가 존재합니다.");
        }

        // 등록할 Entity 객체를 만들고 검증한 입력값을 setter로 채웁니다.
        ExerciseSetRecord record = new ExerciseSetRecord();
        record.setExerciseDiaryId(recordDto.getExerciseDiaryId());
        record.setSetNumber(recordDto.getSetNumber());
        record.setRepetitions(recordDto.getRepetitions());
        record.setWeightKg(recordDto.getWeightKg());
        record.setRestSeconds(recordDto.getRestSeconds());
        record.setCreatedAt(LocalDateTime.now());
        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseSetRecord savedRecord = exerciseSetRecordRepository.save(record);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseSetRecordRepository.flush();
            return toDto(savedRecord);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 세트 기록이 데이터베이스 제약조건과 충돌합니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 세트 기록을 등록할 수 없습니다.");
        }
    }

    // 기존 운동 세트 기록을 조회하고 입력값을 검증해 저장합니다.
    @Transactional
    public ExerciseSetRecordDto updateExerciseSetRecord(
            Long recordId,
            ExerciseSetRecordDto recordDto
    ) {
        if (recordId == null || recordId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_set_record_id는 양수여야 합니다.");
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseSetRecord record = exerciseSetRecordRepository.findById(recordId).orElse(null);
        if (record == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 세트 기록을 찾을 수 없습니다. exercise_set_record_id=" + recordId);
        }
        requireExerciseDiary(record.getExerciseDiaryId());
        // 요청 본문이 없으면 이후 getter 호출을 진행할 수 없으므로 입력 오류를 반환합니다.
        if (recordDto == null) {
            throw new ResponseStatusException(BAD_REQUEST, "운동 세트 기록 정보가 필요합니다.");
        }
        if (recordDto.getExerciseDiaryId() == null || recordDto.getExerciseDiaryId() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_diary_id는 양수인 필수값입니다.");
        }
        if (recordDto.getSetNumber() == null || recordDto.getSetNumber() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "set_number는 양수인 필수값입니다.");
        }
        if (recordDto.getRepetitions() == null || recordDto.getRepetitions() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "repetitions는 양수인 필수값입니다.");
        }
        BigDecimal weight = recordDto.getWeightKg();
        if (weight != null && (weight.compareTo(BigDecimal.ZERO) < 0
                || weight.compareTo(new BigDecimal("9999.99")) > 0 || weight.scale() > 2)) {
            throw new ResponseStatusException(BAD_REQUEST, "weight_kg는 0 이상 9999.99 이하이고 소수 2자리 이하여야 합니다.");
        }
        if (recordDto.getRestSeconds() != null && recordDto.getRestSeconds() < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "rest_seconds는 0 이상이어야 합니다.");
        }

        requireExerciseDiary(recordDto.getExerciseDiaryId());
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!exerciseDiaryRepository.existsById(recordDto.getExerciseDiaryId())) {
            throw new ResponseStatusException(
                    NOT_FOUND,
                    "운동 기록을 찾을 수 없습니다. exercise_diary_id=" + recordDto.getExerciseDiaryId()
            );
        }
        if (exerciseSetRecordRepository.existsByExerciseDiaryIdAndSetNumberAndExerciseSetRecordIdNot(
                recordDto.getExerciseDiaryId(), recordDto.getSetNumber(), recordId)) {
            throw new ResponseStatusException(CONFLICT, "같은 운동 기록에 동일한 세트 번호가 존재합니다.");
        }

        record.setExerciseDiaryId(recordDto.getExerciseDiaryId());
        record.setSetNumber(recordDto.getSetNumber());
        record.setRepetitions(recordDto.getRepetitions());
        record.setWeightKg(recordDto.getWeightKg());
        record.setRestSeconds(recordDto.getRestSeconds());
        try {
            // save()로 변경 사항을 DB에 저장하고 반환된 Entity를 사용합니다.
            ExerciseSetRecord savedRecord = exerciseSetRecordRepository.save(record);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseSetRecordRepository.flush();
            return toDto(savedRecord);
        // DB 제약조건 충돌은 기존 예외 응답 기준에 따라 처리합니다.
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(CONFLICT, "운동 세트 기록이 데이터베이스 제약조건과 충돌합니다.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 세트 기록을 수정할 수 없습니다.");
        }
    }

    // 삭제할 운동 세트 기록의 존재 여부와 소유권을 확인하고 삭제합니다.
    @Transactional
    public void deleteExerciseSetRecord(Long recordId) {
        if (recordId == null || recordId <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "exercise_set_record_id는 양수여야 합니다.");
        }
        // 연결하려는 참조 데이터가 DB에 존재하는지 검사합니다.
        if (!exerciseSetRecordRepository.existsById(recordId)) {
            throw new ResponseStatusException(NOT_FOUND, "운동 세트 기록을 찾을 수 없습니다. exercise_set_record_id=" + recordId);
        }
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseSetRecord record = exerciseSetRecordRepository.findById(recordId).orElse(null);
        if (record == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 세트 기록을 찾을 수 없습니다. exercise_set_record_id=" + recordId);
        }
        requireExerciseDiary(record.getExerciseDiaryId());
        try {
            // 검증을 마친 대상 데이터를 삭제합니다.
            exerciseSetRecordRepository.deleteById(recordId);
            // DB에 변경 SQL을 반영하여 제약조건 오류를 확인합니다.
            exerciseSetRecordRepository.flush();
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "운동 세트 기록을 삭제할 수 없습니다.");
        }
    }





    // Entity의 값을 기존 DTO에 옮겨 반환합니다.
    private ExerciseSetRecordDto toDto(ExerciseSetRecord record) {
        // 조회한 Entity 값을 담아 반환할 DTO 객체를 생성합니다.
        ExerciseSetRecordDto dto = new ExerciseSetRecordDto();
        dto.setExerciseSetRecordId(record.getExerciseSetRecordId());
        dto.setExerciseDiaryId(record.getExerciseDiaryId());
        dto.setSetNumber(record.getSetNumber());
        dto.setRepetitions(record.getRepetitions());
        dto.setWeightKg(record.getWeightKg());
        dto.setRestSeconds(record.getRestSeconds());
        dto.setCreatedAt(record.getCreatedAt());
        return dto;
    }

    // 기록의 소유자가 로그인 회원인지 확인하고, 다른 회원이면 403 오류를 발생시킵니다.
    private void requireOwner(Long ownerId) {
        if (!userDetailsService.memberId().equals(ownerId)) {
            throw new ResponseStatusException(FORBIDDEN, "본인의 데이터만 관리할 수 있습니다.");
        }
    }

    // 상위 운동 기록이 존재하며 본인 소유인지 확인합니다.
    private void requireExerciseDiary(Long diaryId) {
        // Repository의 조회 메서드로 조건에 맞는 데이터를 가져옵니다.
        ExerciseDiary diary = exerciseDiaryRepository.findById(diaryId).orElse(null);
        if (diary == null) {
            throw new ResponseStatusException(NOT_FOUND, "운동 기록을 찾을 수 없습니다.");
        }
        // 대상 데이터를 변경하거나 읽기 전에 로그인 회원의 소유권을 확인합니다.
        requireOwner(diary.getMemberId());
    }

    // 로그인 회원의 운동 기록 번호 목록을 만듭니다.
    private List<Long> exerciseDiaryIds() {
        List<Long> ids = new ArrayList<>();
        for (ExerciseDiary diary : exerciseDiaryRepository.findByMemberIdOrderByExerciseDateAscStartTimeAsc(userDetailsService.memberId())) {
            ids.add(diary.getExerciseDiaryId());
        }
        return ids;
    }
}
