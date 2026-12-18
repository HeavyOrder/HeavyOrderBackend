package kr.co.heavyorder.api.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.infra.repository.ExcavatorModelRepository;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.member.MemberResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final MemberRepository memberRepository;
    private final ExcavatorModelRepository excavatorModelRepository;

    @GetMapping("/me")
    public ApiResponse<MemberResponseDTO> myInfo(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) {
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    @PutMapping("/me/excavator")
    @Transactional
    public ApiResponse<MemberResponseDTO> updateExcavator(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member sessionMember,
            @Valid @RequestBody UpdateExcavatorRequest request,
            HttpServletRequest httpRequest) {
        ExcavatorModel model = excavatorModelRepository.findById(request.excavatorModelId())
                .orElseThrow(() -> new ResourceNotFound("존재하지 않는 굴착기 기종입니다."));
        Member member = memberRepository.findById(sessionMember.getId())
                .orElseThrow(() -> new ResourceNotFound("사용자를 찾을 수 없습니다."));
        member.updateExcavatorModel(model);
        httpRequest.getSession().setAttribute(SessionConst.LOGIN_MEMBER, member);
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    @DeleteMapping("/me/excavator")
    @Transactional
    public ApiResponse<MemberResponseDTO> deleteExcavator(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member sessionMember,
            HttpServletRequest httpRequest) {
        Member member = memberRepository.findById(sessionMember.getId())
                .orElseThrow(() -> new ResourceNotFound("사용자를 찾을 수 없습니다."));
        member.updateExcavatorModel(null);
        httpRequest.getSession().setAttribute(SessionConst.LOGIN_MEMBER, member);
        return ApiResponse.success(MemberResponseDTO.from(member));
    }

    public record UpdateExcavatorRequest(@NotNull Long excavatorModelId) {}
}
