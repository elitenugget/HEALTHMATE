package min.boot.healthmate.exercise_routine_items.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.exercise_routine_items.dto.ExerciseRoutineItemDto;
import min.boot.healthmate.exercise_routine_items.service.ExerciseRoutineItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 루틴 구성 운동 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class ExerciseRoutineItemController {
    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseRoutineItemService service;

    // 루틴 구성 운동 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/exercise-routine-items")
    public List<ExerciseRoutineItemDto> findAllExerciseRoutineItems() {
        return service.findAllExerciseRoutineItems();
    }

    // 루틴 구성 운동 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/exercise-routine-items/{itemId}")
    public ExerciseRoutineItemDto findExerciseRoutineItemById(@PathVariable Long itemId) {
        return service.findExerciseRoutineItemById(itemId);
    }

    // 상위 기록 번호에 속한 루틴 구성 운동을 조회합니다.
    @GetMapping("/api/exercise-routine-items/by-routine/{routineId}")
    public ResponseEntity<List<ExerciseRoutineItemDto>> findExerciseRoutineItemsByRoutineId(@PathVariable Long routineId) {
        List<ExerciseRoutineItemDto> items = service.findExerciseRoutineItemsByRoutineId(routineId);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    // 루틴 구성 운동 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/exercise-routine-items")
    public ResponseEntity<ExerciseRoutineItemDto> insertExerciseRoutineItem(@RequestBody ExerciseRoutineItemDto dto) {
        return new ResponseEntity<>(service.insertExerciseRoutineItem(dto), HttpStatus.CREATED);
    }

    // 루틴 구성 운동 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/exercise-routine-items/{itemId}")
    public ResponseEntity<ExerciseRoutineItemDto> updateExerciseRoutineItem(@PathVariable Long itemId, @RequestBody ExerciseRoutineItemDto dto) {
        return new ResponseEntity<>(service.updateExerciseRoutineItem(itemId, dto), HttpStatus.OK);
    }

    // 루틴 구성 운동 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/exercise-routine-items/{itemId}")
    public ResponseEntity<Void> deleteExerciseRoutineItem(@PathVariable Long itemId) {
        service.deleteExerciseRoutineItem(itemId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

