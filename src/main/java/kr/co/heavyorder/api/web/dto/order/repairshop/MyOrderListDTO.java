package kr.co.heavyorder.api.web.dto.order.repairshop;

import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.domain.order.PurchaseOrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record MyOrderListDTO(Long id, String title, BigDecimal totalAmount, OrderStatus orderStatus, LocalDateTime orderTime) {
    public static MyOrderListDTO from(PurchaseOrder order) {
        List<PurchaseOrderItem> orderedItems = order.getItems();
        String orderTitle = orderedItems.getFirst().getProduct().getName();
        if (orderedItems.size() > 1) {
            orderTitle = String.format("%s 외 %d건", orderTitle, orderedItems.size() - 1);
        }
        return new MyOrderListDTO(order.getId(), orderTitle, order.getTotalAmount(), order.getOrderStatus(), order.getCreatedAt());
    }
}
