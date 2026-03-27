package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.ReservationService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.reservation.ChangeReservationDTO;
import kr.co.heavyorder.api.web.dto.reservation.ReservationDTO;
import kr.co.heavyorder.api.web.dto.reservation.ReservationDriverResponseDTO;
import kr.co.heavyorder.api.web.dto.reservation.ReservationShopResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservation")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    public ApiResponse<Long> addReservation(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member driver, @Valid @RequestBody ReservationDTO reservationDTO) {
        checkRoleType(driver, RoleType.DRIVER);
        Long reservationId = reservationService.registryReservation(driver, reservationDTO);
        return ApiResponse.success(reservationId);
    }

    @GetMapping("/repair-shop")
    public ApiResponse<List<ReservationShopResponseDTO>> getShopReservationList(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member shop,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        checkRoleType(shop, RoleType.REPAIR_SHOP);
        List<Reservation> reservations = date != null
                ? reservationService.getShopReservationsByDate(shop, date)
                : reservationService.getShopReservations(shop);
        return ApiResponse.success(reservations.stream().map(ReservationShopResponseDTO::from).toList());
    }

    @GetMapping("/repair-shop/{id}")
    public ApiResponse<ReservationShopResponseDTO> getShopReservationDetail(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member shop, @PathVariable Long id) {
        checkRoleType(shop, RoleType.REPAIR_SHOP);
        Reservation r = reservationService.getReservationById(id);
        if (!r.getRepairShop().getId().equals(shop.getId()))
            throw new UnauthorizedException("조회 권한이 없습니다.");
        Member driver = r.getDriver();
        return ApiResponse.success(new ReservationShopResponseDTO(r.getId(), driver.getEmail(), driver.getPhoneNumber(), r.getReservationTime(), r.getReservationStatus(), r.getMemo()));
    }

    @PatchMapping("/repair-shop/{id}")
    public ApiResponse<Void> updateStatusReservation(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member shop, @PathVariable Long id, @Valid @RequestBody ChangeReservationDTO dto) {
        checkRoleType(shop, RoleType.REPAIR_SHOP);
        reservationService.changeStatusReservation(id, dto.getStatus(), shop);
        return ApiResponse.success(null);
    }

    @GetMapping("/repair-shop/customers/{driverId}")
    public ApiResponse<List<ReservationShopResponseDTO>> getShopCustomerReservation(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member shop, @PathVariable Long driverId) {
        checkRoleType(shop, RoleType.REPAIR_SHOP);
        List<Reservation> reservations = reservationService.getShopCustomerReservations(shop, driverId);
        List<ReservationShopResponseDTO> list = reservations.stream().map(ReservationShopResponseDTO::from).toList();
        return ApiResponse.success(list);
    }

    @GetMapping("/driver")
    public ApiResponse<List<ReservationDriverResponseDTO>> getMyReservations(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member driver) {
        checkRoleType(driver, RoleType.DRIVER);
        List<ReservationDriverResponseDTO> list = reservationService.getDriverReservations(driver).stream()
                .map(ReservationDriverResponseDTO::from).toList();
        return ApiResponse.success(list);
    }

    @GetMapping("/driver/{id}")
    public ApiResponse<ReservationDriverResponseDTO> getDriverResponseDetail(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member driver, @PathVariable Long id) {
        checkRoleType(driver, RoleType.DRIVER);
        Reservation r = reservationService.getReservationById(id);
        if (!r.getDriver().getId().equals(driver.getId()))
            throw new UnauthorizedException("조회 권한이 없습니다.");
        Member shop = r.getRepairShop();
        return ApiResponse.success(new ReservationDriverResponseDTO(r.getId(), shop.getBusinessName(), shop.getPhoneNumber(), r.getReservationTime(), r.getReservationStatus(), r.getMemo()));
    }

    @PatchMapping("/driver/{id}")
    public ApiResponse<Void> cancelReservation(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member driver, @PathVariable Long id, @Valid @RequestBody ChangeReservationDTO dto) {
        checkRoleType(driver, RoleType.DRIVER);
        ReservationStatus status = dto.getStatus();
        if (status == ReservationStatus.APPROVED || status == ReservationStatus.COMPLETED)
            throw new WrongRequestException("변경할 수 없습니다.");
        reservationService.changeStatusReservation(id, status, driver);
        return ApiResponse.success(null);
    }

    private void checkRoleType(Member member, RoleType role) {
        if (member.getRole() != role)
            throw new UnauthorizedException("권한이 없습니다.");
    }
}
