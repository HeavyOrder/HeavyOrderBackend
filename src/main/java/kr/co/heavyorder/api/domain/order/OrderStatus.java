package kr.co.heavyorder.api.domain.order;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatus{
    PENDING("대기중"),
    APPROVED("주문 승인"),
    SHIPPED("배송 완료"),
    CANCELED("취소됨");

    private final String description;
}
