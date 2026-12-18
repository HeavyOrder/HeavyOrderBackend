package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.MaintenanceService;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.maintenance.MaintenanceRecordRequest;
import kr.co.heavyorder.api.web.dto.maintenance.MaintenanceRecordResponse;
import kr.co.heavyorder.api.web.dto.maintenance.MaintenanceStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @PostMapping("/records")
    public ApiResponse<MaintenanceRecordResponse> record(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember,
            @RequestBody @Valid MaintenanceRecordRequest request) {
        return ApiResponse.success(maintenanceService.record(loginMember, request));
    }

    @GetMapping("/records")
    public ApiResponse<List<MaintenanceRecordResponse>> myRecords(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember) {
        return ApiResponse.success(maintenanceService.findMyRecords(loginMember));
    }

    @GetMapping("/status")
    public ApiResponse<List<MaintenanceStatusResponse>> status(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember) {
        return ApiResponse.success(maintenanceService.getStatus(loginMember));
    }
}
