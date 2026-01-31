package kr.co.heavyorder.api.web.dto.order.supplier;

import kr.co.heavyorder.api.domain.order.OrderStatus;

public record ChangeOrderStatusDTO(Long orderId, OrderStatus toStatus) {
}
