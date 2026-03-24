package kr.co.heavyorder.api.web.dto.reservation;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationDTO {
    private final Long repairShopId;
    private final LocalDateTime time;
    private String memo;
}
