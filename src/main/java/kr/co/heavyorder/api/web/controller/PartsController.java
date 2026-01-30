package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.PartsService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.UnauthorizedException;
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
        return ApiResponse.success(partsService.getAllParts());
    }

    @GetMapping("/search")
    public ApiResponse<List<PartResponseDTO>> searchParts(@ModelAttribute ProductSearchDTO search) {
        return ApiResponse.success(partsService.searchPart(search));
    }

    @GetMapping("/{id}")
    public ApiResponse<PartDetailResponseDTO> showPartDetail(@PathVariable Long id) {
        return ApiResponse.success(partsService.getPartDetailInfo(id));
    }

    @PostMapping()
    public ApiResponse<PartDetailResponseDTO> registryPart(@RequestBody @Valid PartRegisterDTO partInfo, @SessionAttribute(value = SessionConst.LOGIN_MEMBER, required = false) Member member) {
        if (member == null) {
            throw new UnauthorizedException("다시 로그인 해주세요");
        }
        PartDetailResponseDTO savedPart = partsService.registryPart(partInfo, member);
        return ApiResponse.success("상품이 성공적으로 저장되었습니다.", savedPart);
    }
}
