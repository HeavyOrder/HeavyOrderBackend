package kr.co.heavyorder.api.domain.event;

import java.math.BigDecimal;

public record WorkLogSavedEvent(
        Long memberId,
        Long excavatorModelId,
        BigDecimal addedHour,
        boolean isBreaker
) {}
