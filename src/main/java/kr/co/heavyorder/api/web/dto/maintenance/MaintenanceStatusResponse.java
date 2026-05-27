package kr.co.heavyorder.api.web.dto.maintenance;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MaintenanceStatusResponse(
        String partCode,
        String partName,
        Integer intervalHours,
        Integer breakerIntervalHours,
        BigDecimal accumulatedHours,
        BigDecimal accumulatedBreakerHours,
        LocalDateTime lastReplacedAt,
        boolean overdue,
        boolean breakerOverdue
) {}
