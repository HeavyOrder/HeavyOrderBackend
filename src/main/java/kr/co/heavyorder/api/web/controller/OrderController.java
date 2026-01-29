package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.OrderService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/order")
    public ApiResponse<PurchaseOrder> orderItems(@RequestBody List<OrderDTO> orders, @SessionAttribute(SessionConst.LOGIN_MEMBER)Member member) {
        PurchaseOrder order = orderService.createOrder(orders, member);
        return ApiResponse.success(order);
    }
}
