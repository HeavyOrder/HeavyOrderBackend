package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.RepairShopOrderService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.*;
import kr.co.heavyorder.api.web.dto.order.repairshop.MyOrderListDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderDTO;
import kr.co.heavyorder.api.web.dto.order.repairshop.OrderItemResponseDTO;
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
        List<OrderItemResponseDTO> orderedItems = order.getItems().stream().map(OrderItemResponseDTO::from).toList();
        return ApiResponse.success(new OrderResponseDTO(orderedItems, order.getTotalAmount(), order.getOrderStatus(), order.getReceiverName(), order.getPhoneNumber(), order.getAddress(), order.getCreatedAt()));
    }

    @GetMapping("/orders")
    public ApiResponse<List<MyOrderListDTO>> myOrders(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) {
        return ApiResponse.success(repairShopOrderService.getAllMyOrder(member));
    }

    @PatchMapping("/orders/{id}")
    public ApiResponse<OrderResponseDTO> updateOrderStatus(@PathVariable Long id) {
        return ApiResponse.success(repairShopOrderService.cancelOrder(id));
    }
}
