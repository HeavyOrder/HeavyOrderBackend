package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.PartsService;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.PartDetailResponseDTO;
import kr.co.heavyorder.api.web.dto.PartResponseDTO;
import kr.co.heavyorder.api.web.dto.ProductSearchDTO;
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
}
