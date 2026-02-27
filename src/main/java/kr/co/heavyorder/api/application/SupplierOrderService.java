package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.event.OrderEvent;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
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

    public List<PurchaseOrder> getAllMyOrder(Long id) {
        return orderRepository.findBySupplierIdOrderByCreatedAtDesc(id);
    }

    @Transactional
    public void changeOrderStatus(Member member, Long orderId, OrderStatus toStatus) {
        PurchaseOrder order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound("주문 정보가 없습니다."));
        if (!order.getSupplier().getId().equals(member.getId()))
            throw new UnauthorizedException("권한이 없습니다.");
        order.setOrderStatus(toStatus);
        if (toStatus == OrderStatus.SHIPPED) {
            publisher.publishEvent(new OrderEvent(order));
        }
    }
}
