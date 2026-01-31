package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.InventoryService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.InventoryResponseDTO;
import kr.co.heavyorder.api.web.dto.InventorySearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping()
    public ApiResponse<List<InventoryResponseDTO>> getMyInventories(
            @SessionAttribute(value = SessionConst.LOGIN_MEMBER, required = false)Member member, @ModelAttribute InventorySearchDTO searchDTO) {
        if (member == null) {
            throw new UnauthorizedException("다시 로그인해주세요.");
        }
        return ApiResponse.success(inventoryService.searchMyParts(member.getId(), searchDTO));
    }
}
