package min.boot.healthmate.exercise_set_records.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.exercise_set_records.dto.ExerciseSetRecordDto;
import min.boot.healthmate.exercise_set_records.service.ExerciseSetRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 운동 세트 기록 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class ExerciseSetRecordController {

    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseSetRecordService exerciseSetRecordService;

    // 운동 세트 기록 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/exercise-set-records")
    public List<ExerciseSetRecordDto> findAllExerciseSetRecords() {
        return exerciseSetRecordService.findAllExerciseSetRecords();
    }

    // 상위 기록 번호에 속한 운동 세트 기록을 조회합니다.
    @GetMapping("/api/exercise-set-records/by-diary")
    public List<ExerciseSetRecordDto> findExerciseSetRecordsByDiaryId(
            @RequestParam("exercise_diary_id") Long exerciseDiaryId
    ) {
        return exerciseSetRecordService.findExerciseSetRecordsByDiaryId(exerciseDiaryId);
    }

    // 운동 세트 기록 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/exercise-set-records/{recordId}")
    public ExerciseSetRecordDto findExerciseSetRecordById(@PathVariable Long recordId) {
        return exerciseSetRecordService.findExerciseSetRecordById(recordId);
    }

    // 운동 세트 기록 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/exercise-set-records")
    public ResponseEntity<ExerciseSetRecordDto> insertExerciseSetRecord(
            @RequestBody ExerciseSetRecordDto recordDto
    ) {
        return new ResponseEntity<>(
                exerciseSetRecordService.insertExerciseSetRecord(recordDto),
                HttpStatus.CREATED
        );
    }

    // 운동 세트 기록 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/exercise-set-records/{recordId}")
    public ResponseEntity<ExerciseSetRecordDto> updateExerciseSetRecord(
            @PathVariable Long recordId,
            @RequestBody ExerciseSetRecordDto recordDto
    ) {
        return new ResponseEntity<>(
                exerciseSetRecordService.updateExerciseSetRecord(recordId, recordDto),
                HttpStatus.OK
        );
    }

    // 운동 세트 기록 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/exercise-set-records/{recordId}")
    public ResponseEntity<Void> deleteExerciseSetRecord(@PathVariable Long recordId) {
        exerciseSetRecordService.deleteExerciseSetRecord(recordId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

