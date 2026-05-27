package kr.co.heavyorder.api.domain.excavator;

public record MaintenanceRuleDto(
        String partCode,
        String partName,
        Integer intervalHours,
        Integer breakerIntervalHours,
        String inspectionCycle,
        String note
) {}
