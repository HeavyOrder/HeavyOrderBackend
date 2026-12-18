package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.ExcavatorService;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.excavator.ExcavatorBrandResponse;
import kr.co.heavyorder.api.web.dto.excavator.ExcavatorModelResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/excavators")
@RequiredArgsConstructor
public class ExcavatorController {
    private final ExcavatorService excavatorService;

    @GetMapping("/brands")
    public ApiResponse<List<ExcavatorBrandResponse>> brands() {
        return ApiResponse.success(excavatorService.findAllBrands());
    }

    @GetMapping("/brands/{brandId}/models")
    public ApiResponse<List<ExcavatorModelResponse>> modelsByBrand(@PathVariable Long brandId) {
        return ApiResponse.success(excavatorService.findModelsByBrand(brandId));
    }
}
