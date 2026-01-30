package kr.co.heavyorder.api.web.dto;

import kr.co.heavyorder.api.domain.order.OrderStatus;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Value
public class OrderResponseDTO {
    List<OrderItemResponseDTO> orderedItems;
    BigDecimal totalAmount;
    OrderStatus orderStatus;
    String receiverName;
    String phoneNumber;
    String address;
    LocalDateTime orderTime;

}
