package kr.co.heavyorder.api.domain.reservation;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReservationStatus {
    PENDING("대기중"),
    APPROVED("승인됨"),
    COMPLETED("완료됨"),
    CANCELED("취소됨");
    private final String description;
}
