package kr.co.heavyorder.api.web.dto.reservation;

import kr.co.heavyorder.api.domain.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationDriverResponseDTO(Long id, String shopName, String shopPhoneNumber, LocalDateTime time, ReservationStatus status, String memo) {
}
