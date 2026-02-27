package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.RepairShopOrderService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.*;
import kr.co.heavyorder.api.web.dto.order.repairshop.MyOrderListDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RepairShopOrderController {
    private final RepairShopOrderService repairShopOrderService;

    @PostMapping("/orders")
    public ApiResponse<OrderResponseDTO> orderItems(@Valid @RequestBody OrderDTO orderRequest, @SessionAttribute(SessionConst.LOGIN_MEMBER)Member member) {
        PurchaseOrder order = repairShopOrderService.createOrder(orderRequest, member);
        return ApiResponse.success(OrderResponseDTO.from(order));
    }

    @GetMapping("/orders")
    public ApiResponse<List<MyOrderListDTO>> myOrders(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) {
        List<MyOrderListDTO> orders = repairShopOrderService.getAllMyOrder(member).stream()
                .map(MyOrderListDTO::from).toList();
        return ApiResponse.success(orders);
    }

    @PatchMapping("/orders/{id}")
    public ApiResponse<Void> updateOrderStatus(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member, @PathVariable Long id) {
        repairShopOrderService.cancelOrder(member, id);
        return ApiResponse.success(null);
    }
}
