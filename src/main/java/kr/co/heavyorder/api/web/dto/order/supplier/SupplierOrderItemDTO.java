package kr.co.heavyorder.api.web.dto.order.supplier;

import java.math.BigDecimal;

public record SupplierOrderItemDTO(Long productId, String productName, BigDecimal unitPrice, Long quantity, BigDecimal itemTotalAmount) {
}
