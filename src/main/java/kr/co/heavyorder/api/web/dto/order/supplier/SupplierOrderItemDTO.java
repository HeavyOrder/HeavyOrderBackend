package kr.co.heavyorder.api.web.dto.order.supplier;

import kr.co.heavyorder.api.domain.order.PurchaseOrderItem;

import java.math.BigDecimal;

public record SupplierOrderItemDTO(Long productId, String productName, BigDecimal unitPrice, Long quantity, BigDecimal itemTotalAmount) {
    public static SupplierOrderItemDTO from(PurchaseOrderItem item) {
        return new SupplierOrderItemDTO(item.getProduct().getId(),
                item.getProduct().getName(),
                item.getUnitPriceSnapshot(),
                item.getQuantity(),
                item.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(item.getQuantity())));
    }
}
