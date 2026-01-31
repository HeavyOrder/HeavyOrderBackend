package kr.co.heavyorder.api.web.dto.order.repairshop;

import lombok.Value;

@Value
public class OrderItemDTO {
    Long productId;
    Long quantity;
}
