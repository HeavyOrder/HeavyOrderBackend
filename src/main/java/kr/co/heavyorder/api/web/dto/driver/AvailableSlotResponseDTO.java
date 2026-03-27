package kr.co.heavyorder.api.web.dto.driver;

import java.time.LocalDateTime;

public record AvailableSlotResponseDTO(
        LocalDateTime slotTime,
        boolean available
) {}
