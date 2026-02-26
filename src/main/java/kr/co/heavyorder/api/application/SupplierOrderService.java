package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.event.OrderEvent;
import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.infra.repository.PurchaseOrderRepository;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderDTO;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierOrderService {
    private final PurchaseOrderRepository orderRepository;
    private final ApplicationEventPublisher publisher;

    public List<SupplierOrderDTO> getAllMyOrder(Long id) {
        List<PurchaseOrder> myOrders = orderRepository.findBySupplierIdOrderByCreatedAtDesc(id);
        return myOrders.stream().map(order -> {
            List<SupplierOrderItemDTO> items = order.getItems().stream().map(orderItem -> new SupplierOrderItemDTO(
                    orderItem.getProduct().getId(),
                    orderItem.getProduct().getName(),
                    orderItem.getUnitPriceSnapshot(),
                    orderItem.getQuantity(),
                    orderItem.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(orderItem.getQuantity()))
            )).toList();
            return new SupplierOrderDTO(order.getId(), order.getOrderStatus(), order.getCreatedAt(), order.getReceiverName(), order.getPhoneNumber(), order.getAddress(), items);
        }).toList();
    }

    @Transactional
    public void changeOrderStatus(Long orderId, OrderStatus toStatus) {
        PurchaseOrder order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound("주문 정보가 없습니다."));
        order.setOrderStatus(toStatus);
        if (toStatus == OrderStatus.SHIPPED) {
            publisher.publishEvent(new OrderEvent(order));
        }
    }
}
