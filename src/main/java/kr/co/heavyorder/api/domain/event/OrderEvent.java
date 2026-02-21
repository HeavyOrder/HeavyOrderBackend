package kr.co.heavyorder.api.domain.event;

import kr.co.heavyorder.api.domain.order.PurchaseOrder;

public record OrderEvent(PurchaseOrder order) {
}
