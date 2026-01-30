package kr.co.heavyorder.api.web.dto;

import lombok.Value;

@Value
public class OrderItemDTO {
    Long productId;
    Long quantity;
}
