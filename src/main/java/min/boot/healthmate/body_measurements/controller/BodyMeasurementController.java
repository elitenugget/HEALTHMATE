package min.boot.healthmate.body_measurements.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.body_measurements.dto.BodyMeasurementDto;
import min.boot.healthmate.body_measurements.service.BodyMeasurementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

// 신체 측정 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class BodyMeasurementController {

    // 신체 측정 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final BodyMeasurementService bodyMeasurementService;

    // 신체 측정 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/body-measurements")
    public List<BodyMeasurementDto> findAllBodyMeasurements() {
        return bodyMeasurementService.findAllBodyMeasurements();
    }

    // 회원의 최신 신체 측정을 날짜와 번호 기준으로 조회합니다.
    @GetMapping("/api/body-measurements/latest")
    public BodyMeasurementDto findLatestBodyMeasurementByMemberId(
            @RequestParam(name = "member_id") Long memberId
    ) {
        return bodyMeasurementService.findLatestBodyMeasurementByMemberId(memberId);
    }

    // 시작일과 종료일을 지정하여 회원의 해당 기간 신체 측정을 조회합니다.
    @GetMapping("/api/body-measurements/by-period")
    public ResponseEntity<List<BodyMeasurementDto>> findBodyMeasurementsByPeriod(
            @RequestParam("member_id") Long memberId,
            @RequestParam("start_date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("end_date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<BodyMeasurementDto> measurements = bodyMeasurementService.findBodyMeasurementsByPeriod(memberId, startDate, endDate);
        return new ResponseEntity<>(measurements, HttpStatus.OK);
    }

    // 신체 측정 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/body-measurements/{measurementId}")
    public BodyMeasurementDto findBodyMeasurementById(@PathVariable Long measurementId) {
        return bodyMeasurementService.findBodyMeasurementById(measurementId);
    }

    // 신체 측정 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/body-measurements")
    public ResponseEntity<BodyMeasurementDto> insertBodyMeasurement(
            @RequestBody BodyMeasurementDto bodyMeasurementDto
    ) {
        BodyMeasurementDto savedBodyMeasurement = bodyMeasurementService.insertBodyMeasurement(
                bodyMeasurementDto
        );
        return new ResponseEntity<>(savedBodyMeasurement, HttpStatus.CREATED);
    }

    // 신체 측정 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/body-measurements/{measurementId}")
    public ResponseEntity<BodyMeasurementDto> updateBodyMeasurement(
            @PathVariable Long measurementId,
            @RequestBody BodyMeasurementDto bodyMeasurementDto
    ) {
        BodyMeasurementDto updatedBodyMeasurement = bodyMeasurementService.updateBodyMeasurement(
                measurementId,
                bodyMeasurementDto
        );
        return new ResponseEntity<>(updatedBodyMeasurement, HttpStatus.OK);
    }

    // 신체 측정 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/body-measurements/{measurementId}")
    public ResponseEntity<Void> deleteBodyMeasurement(@PathVariable Long measurementId) {
        bodyMeasurementService.deleteBodyMeasurement(measurementId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

