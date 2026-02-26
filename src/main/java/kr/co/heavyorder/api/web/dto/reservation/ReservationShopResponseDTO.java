package kr.co.heavyorder.api.web.dto.reservation;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationShopResponseDTO(Long id, String driverEmail, String driverPhoneNumber, LocalDateTime time, ReservationStatus status, String memo) {
    public static ReservationShopResponseDTO from(Reservation reservation) {
        Member driver = reservation.getDriver();
        return new ReservationShopResponseDTO(reservation.getId(), driver.getEmail(), driver.getPhoneNumber(), reservation.getReservationTime(), reservation.getReservationStatus(), reservation.getMemo());
    }
}
