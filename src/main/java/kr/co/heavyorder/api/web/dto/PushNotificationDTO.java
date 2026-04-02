package kr.co.heavyorder.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.co.heavyorder.api.domain.PushPlatform;

public record PushNotificationDTO(
        @NotBlank String token,
        @NotNull PushPlatform platform
) {
}
