package kr.co.heavyorder.api.web.dto.order.repairshop;

import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(Long orderId, String supplierName, List<OrderItemResponseDTO> orderedItems,
                               BigDecimal totalAmount, OrderStatus orderStatus,
                               String receiverName, String phoneNumber, String address, LocalDateTime orderTime) {
    public static OrderResponseDTO from(PurchaseOrder order) {
        List<OrderItemResponseDTO> items = order.getItems().stream().map(OrderItemResponseDTO::from).toList();
        return new OrderResponseDTO(order.getId(), order.getSupplier().getBusinessName(), items, order.getTotalAmount(), order.getOrderStatus(), order.getReceiverName(), order.getPhoneNumber(), order.getAddress(), order.getCreatedAt());
    }
}
