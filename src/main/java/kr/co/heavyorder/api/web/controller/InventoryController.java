package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.InventoryService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.inventory.InventoryConsumeDTO;
import kr.co.heavyorder.api.web.dto.inventory.InventoryResponseDTO;
import kr.co.heavyorder.api.web.dto.inventory.InventorySearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping()
    public ApiResponse<List<InventoryResponseDTO>> getMyInventories(
            @SessionAttribute(SessionConst.LOGIN_MEMBER)Member member,
            @ModelAttribute InventorySearchDTO searchDTO) {
        return ApiResponse.success(inventoryService.searchMyParts(member.getId(), searchDTO));
    }

    @PatchMapping("")
    public ApiResponse<Void> deductInventory(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member, @Valid @RequestBody InventoryConsumeDTO consumeDTO) {
        inventoryService.deductPartFromMyInventory(member.getId(), consumeDTO);
        return ApiResponse.success("재고 차감 완료", null);
    }
}
