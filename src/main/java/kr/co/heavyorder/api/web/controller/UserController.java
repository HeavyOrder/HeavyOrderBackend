package kr.co.heavyorder.api.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.MemberResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    @GetMapping("/me")
    public ApiResponse<MemberResponseDTO> myInfo(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new UnauthorizedException();
        }
        Member member = (Member) session.getAttribute(SessionConst.LOGIN_MEMBER);
        if (member == null) {
            throw new UnauthorizedException();
        }
        MemberResponseDTO memberResponse = MemberResponseDTO.from(member);
        return ApiResponse.success(memberResponse);
    }
}
