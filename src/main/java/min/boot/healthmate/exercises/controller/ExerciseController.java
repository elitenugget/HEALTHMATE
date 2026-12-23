package min.boot.healthmate.exercises.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.exercises.dto.ExerciseDto;
import min.boot.healthmate.exercises.service.ExerciseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 운동 종류 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class ExerciseController {

    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseService exerciseService;

    // 운동 종류의 검색어, 정렬 방향과 페이지 조건을 받아 조회 결과를 반환합니다.
    @GetMapping("/api/exercises/search")
    public Page<ExerciseDto> searchExercises(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "sort", defaultValue = "asc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<ExerciseDto> result = exerciseService.searchExercises(memberId, keyword, sort, page, size);
        return result;
    }

    // 운동 종류 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/exercises")
    public List<ExerciseDto> findAllExercises() {
        return exerciseService.findAllExercises();
    }

    // 운동 종류 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/exercises/{exerciseId}")
    public ExerciseDto findExerciseById(@PathVariable Long exerciseId) {
        return exerciseService.findExerciseById(exerciseId);
    }

    // 운동 종류 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/exercises")
    public ResponseEntity<ExerciseDto> insertExercise(
            @RequestBody ExerciseDto exerciseDto
    ) {
        ExerciseDto savedExercise = exerciseService.insertExercise(exerciseDto);
        return new ResponseEntity<>(savedExercise, HttpStatus.CREATED);
    }

    // 운동 종류 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/exercises/{exerciseId}")
    public ResponseEntity<ExerciseDto> updateExercise(
            @PathVariable Long exerciseId,
            @RequestBody ExerciseDto exerciseDto
    ) {
        ExerciseDto updatedExercise = exerciseService.updateExercise(exerciseId, exerciseDto);
        return new ResponseEntity<>(updatedExercise, HttpStatus.OK);
    }

    // 운동 종류 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/exercises/{exerciseId}")
    public ResponseEntity<Void> deleteExercise(@PathVariable Long exerciseId) {
        exerciseService.deleteExercise(exerciseId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

