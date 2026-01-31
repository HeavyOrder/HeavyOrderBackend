package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.infra.repository.PurchaseOrderRepository;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderDTO;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderFlatDTO;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierOrderService {
    private final PurchaseOrderRepository orderRepository;

    public List<SupplierOrderDTO> getAllMyOrder(Long id) {
        List<SupplierOrderFlatDTO> flatList = orderRepository.findSupplierOrdersBySupplierId(id);
        return flatList.stream()
                .collect(Collectors.groupingBy(SupplierOrderFlatDTO::orderId))
                .entrySet().stream()
                .map(entry -> {
                    SupplierOrderFlatDTO first = entry.getValue().getFirst();
                    List<SupplierOrderItemDTO> items = entry.getValue().stream()
                            .map(flat -> new SupplierOrderItemDTO(
                                    flat.productId(),
                                    flat.productName(),
                                    flat.unitPrice(),
                                    flat.quantity(),
                                    flat.unitPrice().multiply(BigDecimal.valueOf(flat.quantity()))
                            ))
                            .toList();
                    return new SupplierOrderDTO(first.orderId(), first.orderStatus(), first.orderedAt(), first.receiverName(), first.phoneNumber(), first.address(), items);
                })
                .sorted((a, b) -> b.orderedAt().compareTo(a.orderedAt()))
                .toList();
    }

    @Transactional
    public void changeOrderStatus(Long orderId, OrderStatus toStatus) {
        PurchaseOrder order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFound("주문 상태 변경에 실패했습니다."));
        order.setOrderStatus(toStatus);
    }
}
