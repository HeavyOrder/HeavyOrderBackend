package kr.co.heavyorder.api.web.dto.order.repairshop;

import jakarta.validation.constraints.NotBlank;
import lombok.Value;

import java.util.List;

@Value
public class OrderDTO {
    @NotBlank
    String receiverName;
    @NotBlank
    String phoneNumber;
    @NotBlank
    String address;

    List<OrderItemDTO> items;
}
