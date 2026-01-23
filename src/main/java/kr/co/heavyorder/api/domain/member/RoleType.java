package kr.co.heavyorder.api.domain.member;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RoleType {
    REPAIR_SHOP("공업사"),
    SUPPLIER("부품사"),
    DRIVER("장비기사"),
    ADMIN("관리자");

    private final String description;
}
