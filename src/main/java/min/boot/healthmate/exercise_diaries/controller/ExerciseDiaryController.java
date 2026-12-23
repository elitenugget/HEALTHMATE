package min.boot.healthmate.exercise_diaries.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.exercise_diaries.dto.ExerciseDiaryDto;
import min.boot.healthmate.exercise_diaries.service.ExerciseDiaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

// 운동 기록 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class ExerciseDiaryController {

    // 운동 종류 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final ExerciseDiaryService exerciseDiaryService;

    // 운동 기록 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/exercise-diaries")
    public List<ExerciseDiaryDto> findAllExerciseDiaries() {
        return exerciseDiaryService.findAllExerciseDiaries();
    }

    // 회원 번호를 받아 오늘 날짜의 운동 기록을 조회합니다.
    @GetMapping("/api/exercise-diaries/today")
    public List<ExerciseDiaryDto> findTodayExerciseDiariesByMemberId(
            @RequestParam(name = "member_id") Long memberId
    ) {
        return exerciseDiaryService.findTodayExerciseDiariesByMemberId(memberId);
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 운동 기록을 조회합니다.
    @GetMapping("/api/exercise-diaries/by-member")
    public List<ExerciseDiaryDto> findExerciseDiariesByMemberId(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "exercise_date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate exerciseDate
    ) {
        return exerciseDiaryService.findExerciseDiariesByMemberId(memberId, exerciseDate);
    }

    // 운동 기록 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/exercise-diaries/{exerciseDiaryId}")
    public ExerciseDiaryDto findExerciseDiaryById(
            @PathVariable Long exerciseDiaryId
    ) {
        return exerciseDiaryService.findExerciseDiaryById(exerciseDiaryId);
    }

    // 운동 기록 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/exercise-diaries")
    public ResponseEntity<ExerciseDiaryDto> insertExerciseDiary(
            @RequestBody ExerciseDiaryDto exerciseDiaryDto
    ) {
        ExerciseDiaryDto savedExerciseDiary =
                exerciseDiaryService.insertExerciseDiary(exerciseDiaryDto);
        return new ResponseEntity<>(savedExerciseDiary, HttpStatus.CREATED);
    }

    // 운동 기록 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/exercise-diaries/{exerciseDiaryId}")
    public ResponseEntity<ExerciseDiaryDto> updateExerciseDiary(
            @PathVariable Long exerciseDiaryId,
            @RequestBody ExerciseDiaryDto exerciseDiaryDto
    ) {
        ExerciseDiaryDto updatedExerciseDiary =
                exerciseDiaryService.updateExerciseDiary(exerciseDiaryId, exerciseDiaryDto);
        return new ResponseEntity<>(updatedExerciseDiary, HttpStatus.OK);
    }

    // 운동 기록 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/exercise-diaries/{exerciseDiaryId}")
    public ResponseEntity<Void> deleteExerciseDiary(
            @PathVariable Long exerciseDiaryId
    ) {
        exerciseDiaryService.deleteExerciseDiary(exerciseDiaryId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

