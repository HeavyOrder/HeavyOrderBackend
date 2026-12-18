package kr.co.heavyorder.api.web.dto.worklog;

import kr.co.heavyorder.api.domain.work.WorkLog;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record WorkLogResponse(
        Long id,
        String writerEmail,
        String location,
        Double latitude,
        Double longitude,
        LocalDateTime dateTime,
        String description,
        BigDecimal workingHour,
        boolean isBreaker,
        Long excavatorModelId,
        String excavatorModelName,
        String excavatorBrandName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<WorkLogPhotoResponse> photos
) {
    public static WorkLogResponse from(WorkLog workLog) {
        List<WorkLogPhotoResponse> photoResponses = workLog.getPhotos().stream()
                .sorted(Comparator.comparing(p -> p.getCreatedAt() == null ? LocalDateTime.MIN : p.getCreatedAt()))
                .map(WorkLogPhotoResponse::from)
                .toList();
        var model = workLog.getExcavatorModel();
        return new WorkLogResponse(
                workLog.getId(),
                workLog.getWriter().getEmail(),
                workLog.getLocation(),
                workLog.getLatitude(),
                workLog.getLongitude(),
                workLog.getDateTime(),
                workLog.getDescription(),
                workLog.getWorkingHour(),
                workLog.isBreaker(),
                model != null ? model.getId() : null,
                model != null ? model.getName() : null,
                model != null ? model.getBrand().getName() : null,
                workLog.getCreatedAt(),
                workLog.getUpdatedAt(),
                photoResponses
        );
    }
}
