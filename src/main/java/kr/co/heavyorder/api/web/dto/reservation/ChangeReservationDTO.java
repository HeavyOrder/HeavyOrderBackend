package kr.co.heavyorder.api.web.dto.reservation;

import jakarta.validation.constraints.NotNull;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;
import lombok.Data;

@Data
public class ChangeReservationDTO {
    @NotNull
    private final ReservationStatus status;
}
