package kr.co.heavyorder.api.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.MemberService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final MemberService memberService;

    @PostMapping("/sign-up/machine-driver")
    public ApiResponse<Member> machineDriverSignUp(@Valid @RequestBody MachineDriverDTO machineDriverDTO) {
        Member member = memberService.signUpMachineDriver(machineDriverDTO);
        if (member == null) {
            return ApiResponse.fail("입력 정보가 올바르지 않습니다.");
        }
        return ApiResponse.success(member);
    }

    @PostMapping("/sign-up/repair-shop")
    public ApiResponse<Member> repairShopSignUp(@Valid @RequestBody RepairShopDTO repairShopDTO) {
        Member member = memberService.signUpRepairShop(repairShopDTO);
        if (member == null) {
            return ApiResponse.fail("입력 정보가 올바르지 않습니다.");
        }
        return ApiResponse.success(member);
    }

    @PostMapping("/sign-up/supplier-company")
    public ApiResponse<Member> supplierCompanySignUp(@Valid @RequestBody SupplierCompanyDTO supplierCompanyDTO) {
        Member member = memberService.signUpSupplierCompany(supplierCompanyDTO);
        if (member == null) {
            return ApiResponse.fail("입력 정보가 올바르지 않습니다.");
        }
        return ApiResponse.success(member);
    }

    @PostMapping("/login")
    public ApiResponse<Member> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        Member member = memberService.login(loginDTO);
        if (member == null) {
            return ApiResponse.fail("입력 정보가 올바르지 않습니다.");
        }
        //성공 로직
        request.getSession().setAttribute(SessionConst.LOGIN_MEMBER, member);
        return ApiResponse.success(member);
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request) {
        request.getSession().invalidate();  // 세션 무효화
    }
}
