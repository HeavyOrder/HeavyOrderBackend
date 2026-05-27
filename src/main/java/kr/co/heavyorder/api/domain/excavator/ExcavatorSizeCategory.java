package kr.co.heavyorder.api.domain.excavator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExcavatorSizeCategory {
    SMALL("소형"),
    MEDIUM("중형"),
    LARGE("대형"),
    EXTRA_LARGE("초대형");

    private final String description;
}
