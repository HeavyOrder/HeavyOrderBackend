package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.OrderStatus;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.domain.order.PurchaseOrderItem;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.ProductRepository;
import kr.co.heavyorder.api.infra.repository.PurchaseOrderRepository;
import kr.co.heavyorder.api.web.dto.order.repairshop.MyOrderListDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderItemDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RepairShopOrderService {
    private final PurchaseOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;

    public PurchaseOrder createOrder(OrderDTO orderRequest, Member buyer) {
        ArrayList<PurchaseOrderItem> items = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        Long supplierId = productRepository.findById(orderRequest.getItems().getFirst().getProductId()).orElseThrow(() -> new ResourceNotFound("존재하지 않는 상품입니다.")).getSupplier().getId();
        for (OrderItemDTO itemInfo : orderRequest.getItems()) {
            Product product = productRepository.findById(itemInfo.getProductId()).orElseThrow(() -> new ResourceNotFound("존재하지 않는 상품입니다."));
            if (!product.getSupplier().getId().equals(supplierId)) {
                throw new WrongRequestException("하나의 주문에는 하나의 공급자의 상품만 담을 수 있습니다.");
            }
            PurchaseOrderItem item = PurchaseOrderItem.builder()
                    .product(product).quantity(itemInfo.getQuantity()).unitPriceSnapshot(product.getPrice()).build();
            items.add(item);
            totalPrice = totalPrice.add(product.getPrice().multiply(BigDecimal.valueOf(itemInfo.getQuantity())));
        }

        Member supplier = memberRepository.findById(supplierId)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFound("공급자 정보가 없습니다."));
        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .buyer(buyer).supplier(supplier).totalAmount(totalPrice).orderStatus(OrderStatus.PENDING)
                .receiverName(orderRequest.getReceiverName()).phoneNumber(orderRequest.getPhoneNumber()).address(orderRequest.getAddress()).build();
        items.forEach(purchaseOrder::addOrderItem);

        return orderRepository.save(purchaseOrder);
    }

    public List<PurchaseOrder> getAllMyOrder(Member buyer) {
        return orderRepository.findByBuyerId(buyer.getId());
    }

    public void cancelOrder(Member member, Long id) {
        PurchaseOrder order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFound("주문 정보가 없습니다."));
        if (!order.getBuyer().getId().equals(member.getId()))
            throw new UnauthorizedException("권한이 없습니다.");
        order.setOrderStatus(OrderStatus.CANCELED);
    }
}
