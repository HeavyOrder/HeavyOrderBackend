package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.PushNotificationService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.PushNotificationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!test")
@RequiredArgsConstructor
@RequestMapping("/push/token")
public class PushNotificationController {

    private final PushNotificationService pushNotificationService;

    @PostMapping
    public ApiResponse<Void> savePushToken(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @Valid @RequestBody PushNotificationDTO dto
    ) {
        pushNotificationService.savePushToken(member, dto);
        return ApiResponse.success("푸시 토큰 등록 완료", null);
    }

    @DeleteMapping
    public ApiResponse<Void> removePushToken(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @RequestParam String token
    ) {
        pushNotificationService.removePushToken(member, token);
        return ApiResponse.success("푸시 토큰 삭제 완료", null);
    }
}
