package kr.co.heavyorder.api.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.AuthService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.*;
import kr.co.heavyorder.api.web.dto.member.MachineDriverDTO;
import kr.co.heavyorder.api.web.dto.member.MemberResponseDTO;
import kr.co.heavyorder.api.web.dto.member.RepairShopDTO;
import kr.co.heavyorder.api.web.dto.member.SupplierCompanyDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

// 응답은 엔티티 대신 MemberResponseDTO로 내보낸다. (엔티티를 직렬화하면 password 해시 등 내부 필드가 노출된다)
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/sign-up/machine-driver")
    public ApiResponse<MemberResponseDTO> machineDriverSignUp(@Valid @RequestBody MachineDriverDTO machineDriverDTO) {
        Member member = authService.signUpMachineDriver(machineDriverDTO);
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    @PostMapping("/sign-up/repair-shop")
    public ApiResponse<MemberResponseDTO> repairShopSignUp(@Valid @RequestBody RepairShopDTO repairShopDTO) {
        Member member = authService.signUpRepairShop(repairShopDTO);
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    @PostMapping("/sign-up/supplier-company")
    public ApiResponse<MemberResponseDTO> supplierCompanySignUp(@Valid @RequestBody SupplierCompanyDTO supplierCompanyDTO) {
        Member member = authService.signUpSupplierCompany(supplierCompanyDTO);
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    @PostMapping("/login")
    public ApiResponse<MemberResponseDTO> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        Member member = authService.login(loginDTO);
        request.getSession().setAttribute(SessionConst.LOGIN_MEMBER, member);
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request) {
        request.getSession().invalidate();  // 세션 무효화
    }

    @DeleteMapping("/account")
    public ApiResponse<Void> deleteAccount(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            HttpServletRequest request) {
        authService.deleteAccount(member);
        request.getSession().invalidate();
        return ApiResponse.success("회원 탈퇴가 완료되었습니다.", null);
    }
}
