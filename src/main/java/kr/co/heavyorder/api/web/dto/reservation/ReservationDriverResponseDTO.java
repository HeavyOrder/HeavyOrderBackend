package kr.co.heavyorder.api.web.dto.reservation;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationDriverResponseDTO(Long id, String shopName, String shopPhoneNumber, LocalDateTime time, ReservationStatus status, String memo) {
    public static ReservationDriverResponseDTO from(Reservation reservation) {
        Member shop = reservation.getRepairShop();
        return new ReservationDriverResponseDTO(reservation.getId(), shop.getBusinessName(), shop.getPhoneNumber(), reservation.getReservationTime(), reservation.getReservationStatus(), reservation.getMemo());
    }
}
