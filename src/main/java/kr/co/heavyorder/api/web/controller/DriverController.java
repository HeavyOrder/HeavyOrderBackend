package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.DriverService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.driver.AvailableSlotResponseDTO;
import kr.co.heavyorder.api.web.dto.driver.FavoriteShopResponseDTO;
import kr.co.heavyorder.api.web.dto.driver.RepairShopDetailResponseDTO;
import kr.co.heavyorder.api.web.dto.driver.RepairShopListResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/driver")
public class DriverController {

    private final DriverService driverService;

    @GetMapping("/repair-shops")
    public ApiResponse<List<RepairShopListResponseDTO>> getNearbyRepairShops(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember,
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "50") double radius
    ) {
        checkRoleType(loginMember, RoleType.DRIVER);
        return ApiResponse.success(driverService.findNearbyRepairShops(loginMember, lat, lng, radius));
    }

    @GetMapping("/repair-shops/{shopId}")
    public ApiResponse<RepairShopDetailResponseDTO> getRepairShopDetail(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember,
            @PathVariable Long shopId
    ) {
        checkRoleType(loginMember, RoleType.DRIVER);
        return ApiResponse.success(driverService.getRepairShopDetail(shopId, loginMember));
    }

    @GetMapping("/repair-shops/{shopId}/slots")
    public ApiResponse<List<AvailableSlotResponseDTO>> getAvailableSlots(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember,
            @PathVariable Long shopId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        checkRoleType(loginMember, RoleType.DRIVER);
        return ApiResponse.success(driverService.getAvailableSlots(shopId, date));
    }

    @PostMapping("/repair-shops/{shopId}/favorite")
    public ApiResponse<Void> addFavorite(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember,
            @PathVariable Long shopId
    ) {
        checkRoleType(loginMember, RoleType.DRIVER);
        driverService.addFavorite(loginMember, shopId);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/repair-shops/{shopId}/favorite")
    public ApiResponse<Void> removeFavorite(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember,
            @PathVariable Long shopId
    ) {
        checkRoleType(loginMember, RoleType.DRIVER);
        driverService.removeFavorite(loginMember, shopId);
        return ApiResponse.success(null);
    }

    @GetMapping("/favorites")
    public ApiResponse<List<FavoriteShopResponseDTO>> getFavoriteShops(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member loginMember
    ) {
        checkRoleType(loginMember, RoleType.DRIVER);
        return ApiResponse.success(driverService.getFavoriteShops(loginMember));
    }

    private void checkRoleType(Member member, RoleType role) {
        if (member.getRole() != role)
            throw new UnauthorizedException("권한이 없습니다.");
    }
}
