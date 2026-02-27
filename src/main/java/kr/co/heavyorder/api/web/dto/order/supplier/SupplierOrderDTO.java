package kr.co.heavyorder.api.web.dto.order.supplier;

import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;

import java.time.LocalDateTime;
import java.util.List;

public record SupplierOrderDTO(Long orderId, OrderStatus orderStatus, LocalDateTime orderedAt, String receiverName, String phoneNumber, String address, List<SupplierOrderItemDTO> items) {
    public static SupplierOrderDTO from(PurchaseOrder order) {
        List<SupplierOrderItemDTO> items = order.getItems().stream()
                .map(SupplierOrderItemDTO::from).toList();
        return new SupplierOrderDTO(order.getId(), order.getOrderStatus(), order.getCreatedAt(), order.getReceiverName(), order.getPhoneNumber(), order.getAddress(), items);
    }
}
