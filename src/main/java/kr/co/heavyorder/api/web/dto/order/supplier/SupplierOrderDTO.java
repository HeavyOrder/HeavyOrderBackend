package kr.co.heavyorder.api.web.dto.order.supplier;

import kr.co.heavyorder.api.domain.order.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public record SupplierOrderDTO(Long orderId, OrderStatus orderStatus, LocalDateTime orderedAt, String receiverName, String phoneNumber, String address, List<SupplierOrderItemDTO> items) {
}
