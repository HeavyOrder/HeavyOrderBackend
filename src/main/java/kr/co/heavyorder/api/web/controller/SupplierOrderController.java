package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.SupplierOrderService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.order.supplier.ChangeOrderStatusDTO;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/supplier")
public class SupplierOrderController {
    private final SupplierOrderService supplierOrderService;

    @GetMapping("/orders")
    public ApiResponse<List<SupplierOrderDTO>> getMyOrders(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) {
        if (member.getRole() == RoleType.DRIVER || member.getRole() == RoleType.REPAIR_SHOP) {
            throw new UnauthorizedException("접근 권한이 없습니다.");
        }
        return ApiResponse.success(supplierOrderService.getAllMyOrder(member.getId()));
    }

    @PatchMapping("/orders")
    public ApiResponse<Void> changeOrderStatus(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member, @RequestBody ChangeOrderStatusDTO statusDTO) {
        if (member.getRole() == RoleType.DRIVER || member.getRole() == RoleType.REPAIR_SHOP) {
            throw new UnauthorizedException("접근 권한이 없습니다.");
        }
        supplierOrderService.changeOrderStatus(statusDTO.orderId(), statusDTO.toStatus());
        return ApiResponse.success("상태 변경 완료", null);
    }
}
