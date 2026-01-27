package kr.co.heavyorder.api.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.MemberResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class HomeController {
    @GetMapping("/")
    public ApiResponse<MemberResponseDTO> home(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ApiResponse.fail("로그인이 필요한 사용자입니다.");
        }
        Member member = (Member) session.getAttribute(SessionConst.LOGIN_MEMBER);
        if (member == null) {
            return ApiResponse.fail("로그인이 필요한 사용자입니다.");
        }
        return ApiResponse.success("로그인이 된 사용자입니다.", MemberResponseDTO.from(member));
    }

}
