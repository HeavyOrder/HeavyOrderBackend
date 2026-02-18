package kr.co.heavyorder.api.web.dto.reservation;

import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationShopResponseDTO(Long id, String driverEmail, String driverPhoneNumber, LocalDateTime time, ReservationStatus status, String memo) {
}
