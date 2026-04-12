package kr.co.heavyorder.api.domain.event;

import kr.co.heavyorder.api.domain.reservation.Reservation;

public record ReservationCreatedEvent(Reservation reservation) {
}
