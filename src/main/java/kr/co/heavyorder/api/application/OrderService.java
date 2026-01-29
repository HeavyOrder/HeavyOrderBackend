package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.domain.order.PurchaseOrderItem;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.infra.repository.PurchaseOrderRepository;
import kr.co.heavyorder.api.web.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {
    private final PurchaseOrderRepository orderRepository;

    public PurchaseOrder createOrder(List<OrderDTO> orders, Member buyer) {
        ArrayList<PurchaseOrderItem> items = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderDTO order : orders) {
            Product product = order.getProduct();
            PurchaseOrderItem item = PurchaseOrderItem.builder()
                    .product(product).quantity(order.getQuantity()).unitPriceSnapshot(product.getPrice()).build();
            items.add(item);
            totalPrice = totalPrice.add(product.getPrice().multiply(BigDecimal.valueOf(order.getQuantity())));
        }
        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .buyer(buyer).totalAmount(totalPrice).orderStatus(OrderStatus.PENDING).build();
        items.forEach(purchaseOrder::addOrderItem);

        return orderRepository.save(purchaseOrder);
    }

}
