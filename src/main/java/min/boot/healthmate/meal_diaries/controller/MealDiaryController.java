package min.boot.healthmate.meal_diaries.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.meal_diaries.dto.MealDiaryDto;
import min.boot.healthmate.meal_diaries.service.MealDiaryService;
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

// 식단 기록 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class MealDiaryController {

    // 식단 기록 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MealDiaryService mealDiaryService;

    // 회원 번호 및 전달된 조회 조건에 맞는 식단 기록을 조회합니다.
    @GetMapping("/api/meal-diaries/by-member")
    public List<MealDiaryDto> findMealsByMember(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "meal_date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mealDate
    ) {
        return mealDiaryService.findMealsByMember(memberId, mealDate);
    }

    // 식단 기록 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/meal-diaries")
    public List<MealDiaryDto> findAllMealDiaries() {
        return mealDiaryService.findAllMealDiaries();
    }

    // 회원 번호를 받아 오늘 날짜의 식단 기록을 조회합니다.
    @GetMapping("/api/meal-diaries/today")
    public List<MealDiaryDto> findTodayMealDiariesByMemberId(
            @RequestParam(name = "member_id") Long memberId
    ) {
        return mealDiaryService.findTodayMealDiariesByMemberId(memberId);
    }

    // 식단 기록 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/meal-diaries/{mealDiaryId}")
    public MealDiaryDto findMealDiaryById(@PathVariable Long mealDiaryId) {
        return mealDiaryService.findMealDiaryById(mealDiaryId);
    }

    // 식단 기록 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/meal-diaries")
    public ResponseEntity<MealDiaryDto> insertMealDiary(
            @RequestBody MealDiaryDto mealDiaryDto
    ) {
        MealDiaryDto savedMealDiary = mealDiaryService.insertMealDiary(mealDiaryDto);
        return new ResponseEntity<>(savedMealDiary, HttpStatus.CREATED);
    }

    // 식단 기록 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/meal-diaries/{mealDiaryId}")
    public ResponseEntity<MealDiaryDto> updateMealDiary(
            @PathVariable Long mealDiaryId,
            @RequestBody MealDiaryDto mealDiaryDto
    ) {
        MealDiaryDto updatedMealDiary = mealDiaryService.updateMealDiary(
                mealDiaryId,
                mealDiaryDto
        );
        return new ResponseEntity<>(updatedMealDiary, HttpStatus.OK);
    }

    // 식단 기록 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/meal-diaries/{mealDiaryId}")
    public ResponseEntity<Void> deleteMealDiary(@PathVariable Long mealDiaryId) {
        mealDiaryService.deleteMealDiary(mealDiaryId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

