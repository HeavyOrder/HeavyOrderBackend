package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.PartsService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.product.PartDetailResponseDTO;
import kr.co.heavyorder.api.web.dto.product.PartRegisterDTO;
import kr.co.heavyorder.api.web.dto.product.PartResponseDTO;
import kr.co.heavyorder.api.web.dto.product.ProductSearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parts")
@RequiredArgsConstructor
public class PartsController {
    private final PartsService partsService;

    @GetMapping()
    public ApiResponse<List<PartResponseDTO>> partsList() {
        List<PartResponseDTO> parts = partsService.getAllParts().stream()
                .map(PartResponseDTO::from)
                .toList();
        return ApiResponse.success(parts);
    }

    @GetMapping("/search")
    public ApiResponse<List<PartResponseDTO>> searchParts(@ModelAttribute ProductSearchDTO search) {
        List<PartResponseDTO> parts = partsService.searchPart(search).stream()
                .map(PartResponseDTO::from)
                .toList();
        return ApiResponse.success(parts);
    }

    @GetMapping("/{id}")
    public ApiResponse<PartDetailResponseDTO> showPartDetail(@PathVariable Long id) {
        Product part = partsService.getPartDetailInfo(id);
        return ApiResponse.success(PartDetailResponseDTO.from(part));
    }

    @PostMapping()
    public ApiResponse<Long> registryPart(
            @RequestBody @Valid PartRegisterDTO partInfo, @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) {
        Long partId = partsService.registryPart(partInfo, member);
        return ApiResponse.success("상품이 성공적으로 저장되었습니다.", partId);
    }
}
