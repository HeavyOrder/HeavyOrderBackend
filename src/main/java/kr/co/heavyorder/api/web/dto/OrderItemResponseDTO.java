package kr.co.heavyorder.api.web.dto;

import kr.co.heavyorder.api.domain.order.PurchaseOrderItem;
import kr.co.heavyorder.api.domain.product.Product;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class OrderItemResponseDTO {
    private Long id;
    private String supplier;
    private String name;
    private BigDecimal price;
    private Long quantity;
    
    public static OrderItemResponseDTO from(PurchaseOrderItem orderItem) {
        Product product = orderItem.getProduct();
        return new OrderItemResponseDTO(product.getId(), product.getSupplier().getBusinessName(), product.getName(), product.getPrice(), orderItem.getQuantity());
    }
}
