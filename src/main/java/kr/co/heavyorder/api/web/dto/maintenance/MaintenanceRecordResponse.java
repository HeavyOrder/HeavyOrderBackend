package kr.co.heavyorder.api.web.dto.maintenance;

import kr.co.heavyorder.api.domain.maintenance.MaintenanceHistory;

import java.time.LocalDateTime;

public record MaintenanceRecordResponse(
        Long id,
        String partCode,
        String partName,
        Long excavatorModelId,
        String excavatorModelName,
        LocalDateTime replacedAt,
        String note,
        LocalDateTime createdAt
) {
    public static MaintenanceRecordResponse from(MaintenanceHistory history) {
        return new MaintenanceRecordResponse(
                history.getId(),
                history.getPartCode(),
                history.getPartName(),
                history.getExcavatorModel().getId(),
                history.getExcavatorModel().getName(),
                history.getReplacedAt(),
                history.getNote(),
                history.getCreatedAt()
        );
    }
}
