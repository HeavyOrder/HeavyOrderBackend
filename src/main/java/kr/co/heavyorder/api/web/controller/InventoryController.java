package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.InventoryService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.inventory.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping
    public ApiResponse<List<InventoryResponseDTO>> getMyInventories(
            @SessionAttribute(SessionConst.LOGIN_MEMBER)Member member,
            @ModelAttribute InventorySearchDTO searchDTO) {
        List<InventoryResponseDTO> list = inventoryService.searchMyParts(member.getId(), searchDTO).stream()
                .map(InventoryResponseDTO::from)
                .toList();
        return ApiResponse.success(list);
    }

    @PatchMapping("/{id}/consume")
    public ApiResponse<Boolean> deductInventory(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member, @PathVariable Long id, @Valid @RequestBody InventoryConsumeDTO consumeDTO) {
        boolean isShortage = inventoryService.deductPartFromMyInventory(member, id, consumeDTO);
        return ApiResponse.success("재고 차감 완료", isShortage);
    }

    @PatchMapping("/{id}/restock")
    public ApiResponse<Void> addInventory(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member, @PathVariable Long id, @Valid @RequestBody InventoryRestockDTO restockDTO) {
        inventoryService.addPartToMyInventory(member, id, restockDTO);
        return ApiResponse.success("재고 입고 완료", null);
    }

    @PostMapping
    public ApiResponse<Long> makeInventory(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member, @Valid @RequestBody InventoryMakeDTO makeDTO) {
        Long id = inventoryService.makeNewInventory(member, makeDTO);
        return ApiResponse.success(id);
    }
}
