package min.boot.healthmate.exercise_routines.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.exercise_routines.dto.ExerciseRoutineDto;
import min.boot.healthmate.exercise_routines.service.ExerciseRoutineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 운동 루틴 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class ExerciseRoutineController {
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRoutineService exerciseRoutineService;

    // 운동 루틴의 검색어, 정렬 방향과 페이지 조건을 받아 조회 결과를 반환합니다.
    @GetMapping("/api/exercise-routines/search")
    public Page<ExerciseRoutineDto> searchExerciseRoutines(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "sort", defaultValue = "asc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<ExerciseRoutineDto> result = exerciseRoutineService.searchExerciseRoutines(memberId, keyword, sort, page, size);
        return result;
    }

    // 운동 루틴 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/exercise-routines")
    public List<ExerciseRoutineDto> findAllExerciseRoutines() {
        return exerciseRoutineService.findAllExerciseRoutines();
    }

    // 운동 루틴 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/exercise-routines/{routineId}")
    public ExerciseRoutineDto findExerciseRoutineById(@PathVariable Long routineId) {
        return exerciseRoutineService.findExerciseRoutineById(routineId);
    }

    // 운동 루틴 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/exercise-routines")
    public ResponseEntity<ExerciseRoutineDto> insertExerciseRoutine(@RequestBody ExerciseRoutineDto dto) {
        return new ResponseEntity<>(exerciseRoutineService.insertExerciseRoutine(dto), HttpStatus.CREATED);
    }

    // 운동 루틴 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/exercise-routines/{routineId}")
    public ResponseEntity<ExerciseRoutineDto> updateExerciseRoutine(@PathVariable Long routineId, @RequestBody ExerciseRoutineDto dto) {
        return new ResponseEntity<>(exerciseRoutineService.updateExerciseRoutine(routineId, dto), HttpStatus.OK);
    }

    // 운동 루틴 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/exercise-routines/{routineId}")
    public ResponseEntity<Void> deleteExerciseRoutine(@PathVariable Long routineId) {
        exerciseRoutineService.deleteExerciseRoutine(routineId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

