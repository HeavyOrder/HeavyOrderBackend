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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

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

    @PostMapping("/{id}/image")
    public ApiResponse<String> uploadPartImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image,
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member) throws IOException {
        String imageUrl = partsService.uploadPartImage(id, image, member);
        return ApiResponse.success("이미지가 성공적으로 업로드되었습니다.", imageUrl);
    }
}
