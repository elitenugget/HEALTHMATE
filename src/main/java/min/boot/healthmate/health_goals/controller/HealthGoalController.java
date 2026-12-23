package min.boot.healthmate.health_goals.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.health_goals.dto.HealthGoalDto;
import min.boot.healthmate.health_goals.service.HealthGoalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 건강 목표 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class HealthGoalController {

    // 건강 목표 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final HealthGoalService healthGoalService;

    // 건강 목표 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/health-goals")
    public List<HealthGoalDto> findAllHealthGoals() {
        return healthGoalService.findAllHealthGoals();
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 건강 목표을 조회합니다.
    @GetMapping("/api/health-goals/by-member")
    public ResponseEntity<List<HealthGoalDto>> findHealthGoalsByMemberId(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "goal_status", required = false) String goalStatus
    ) {
        List<HealthGoalDto> goals = healthGoalService.findHealthGoalsByMemberId(memberId, goalStatus);
        return new ResponseEntity<>(goals, HttpStatus.OK);
    }

    // 건강 목표 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/health-goals/{goalId}")
    public HealthGoalDto findHealthGoalById(@PathVariable Long goalId) {
        return healthGoalService.findHealthGoalById(goalId);
    }

    // 건강 목표 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/health-goals")
    public ResponseEntity<HealthGoalDto> insertHealthGoal(
            @RequestBody HealthGoalDto healthGoalDto
    ) {
        HealthGoalDto savedHealthGoal = healthGoalService.insertHealthGoal(healthGoalDto);
        return new ResponseEntity<>(savedHealthGoal, HttpStatus.CREATED);
    }

    // 건강 목표 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/health-goals/{goalId}")
    public ResponseEntity<HealthGoalDto> updateHealthGoal(
            @PathVariable Long goalId,
            @RequestBody HealthGoalDto healthGoalDto
    ) {
        HealthGoalDto updatedHealthGoal = healthGoalService.updateHealthGoal(goalId, healthGoalDto);
        return new ResponseEntity<>(updatedHealthGoal, HttpStatus.OK);
    }

    // 건강 목표 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/health-goals/{goalId}")
    public ResponseEntity<Void> deleteHealthGoal(@PathVariable Long goalId) {
        healthGoalService.deleteHealthGoal(goalId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

