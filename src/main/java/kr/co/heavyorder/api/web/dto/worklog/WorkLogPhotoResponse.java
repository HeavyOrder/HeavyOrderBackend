package kr.co.heavyorder.api.web.dto.worklog;

import kr.co.heavyorder.api.domain.work.WorkLogPhoto;
import kr.co.heavyorder.api.domain.work.WorkLogPhotoType;

import java.time.LocalDateTime;

public record WorkLogPhotoResponse(
        Long id,
        String url,
        WorkLogPhotoType type,
        LocalDateTime takenAt,
        LocalDateTime createdAt
) {
    public static WorkLogPhotoResponse from(WorkLogPhoto photo) {
        return new WorkLogPhotoResponse(
                photo.getId(),
                photo.getUrl(),
                photo.getType(),
                photo.getTakenAt(),
                photo.getCreatedAt()
        );
    }
}
