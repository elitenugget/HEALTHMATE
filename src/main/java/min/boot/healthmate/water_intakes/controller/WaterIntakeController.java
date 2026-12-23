package min.boot.healthmate.water_intakes.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.water_intakes.dto.WaterIntakeDto;
import min.boot.healthmate.water_intakes.service.WaterIntakeService;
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
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

// 수분 섭취 기록 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class WaterIntakeController {

    // 수분 섭취 기록 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final WaterIntakeService waterIntakeService;

    // 수분 섭취 기록 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/water-intakes")
    public List<WaterIntakeDto> findAllWaterIntakes() {
        return waterIntakeService.findAllWaterIntakes();
    }

    // 회원 번호를 받아 오늘 날짜의 수분 섭취 기록을 조회합니다.
    @GetMapping("/api/water-intakes/today")
    public List<WaterIntakeDto> findTodayWaterIntakesByMemberId(
            @RequestParam(name = "member_id") Long memberId
    ) {
        return waterIntakeService.findTodayWaterIntakesByMemberId(memberId);
    }

    // 회원 번호 및 전달된 조회 조건에 맞는 수분 섭취 기록을 조회합니다.
    @GetMapping("/api/water-intakes/by-date")
    public ResponseEntity<List<WaterIntakeDto>> findWaterIntakesByDate(
            @RequestParam("member_id") Long memberId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<WaterIntakeDto> records = waterIntakeService.findWaterIntakesByDate(memberId, date);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    // 수분 섭취 기록 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/water-intakes/{waterIntakeId}")
    public WaterIntakeDto findWaterIntakeById(@PathVariable Long waterIntakeId) {
        return waterIntakeService.findWaterIntakeById(waterIntakeId);
    }

    // 수분 섭취 기록 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/water-intakes")
    public ResponseEntity<WaterIntakeDto> createWaterIntake(@RequestBody WaterIntakeDto waterIntakeDto) {
        WaterIntakeDto savedWaterIntake = waterIntakeService.createWaterIntake(waterIntakeDto);
        return new ResponseEntity<>(savedWaterIntake, HttpStatus.CREATED);
    }

    // 수분 섭취 기록 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/water-intakes/{waterIntakeId}")
    public WaterIntakeDto updateWaterIntake(
            @PathVariable Long waterIntakeId,
            @RequestBody WaterIntakeDto waterIntakeDto
    ) {
        return waterIntakeService.updateWaterIntake(waterIntakeId, waterIntakeDto);
    }

    // 수분 섭취 기록 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/water-intakes/{waterIntakeId}")
    public ResponseEntity<Void> deleteWaterIntake(@PathVariable Long waterIntakeId) {
        waterIntakeService.deleteWaterIntake(waterIntakeId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

