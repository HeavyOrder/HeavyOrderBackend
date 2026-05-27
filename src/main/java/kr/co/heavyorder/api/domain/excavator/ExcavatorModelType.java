package kr.co.heavyorder.api.domain.excavator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExcavatorModelType {
    CRAWLER("크롤러(무한궤도)"),
    WHEEL("휠(타이어)");

    private final String description;
}
