package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.member.MemberResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/user")
public class UserController {
    @GetMapping("/me")
    public ApiResponse<MemberResponseDTO> myInfo(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) {
        MemberResponseDTO memberResponse = MemberResponseDTO.from(member);
        return ApiResponse.success(memberResponse);
    }
}
