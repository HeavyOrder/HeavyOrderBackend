package kr.co.heavyorder.api.web.dto.order.supplier;

import kr.co.heavyorder.api.domain.order.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SupplierOrderFlatDTO(Long orderId, OrderStatus orderStatus, LocalDateTime orderedAt, String receiverName, String phoneNumber, String address,
                                   Long productId, String productName, BigDecimal unitPrice, Long quantity) {
}
