package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.excavator.ExcavatorBrand;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.infra.repository.ExcavatorBrandRepository;
import kr.co.heavyorder.api.infra.repository.ExcavatorModelRepository;
import kr.co.heavyorder.api.web.dto.excavator.ExcavatorBrandResponse;
import kr.co.heavyorder.api.web.dto.excavator.ExcavatorModelResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ExcavatorService {
    private final ExcavatorBrandRepository brandRepository;
    private final ExcavatorModelRepository modelRepository;

    public List<ExcavatorBrandResponse> findAllBrands() {
        return brandRepository.findAll().stream()
                .map(ExcavatorBrandResponse::from)
                .toList();
    }

    public List<ExcavatorModelResponse> findModelsByBrand(Long brandId) {
        ExcavatorBrand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFound("존재하지 않는 브랜드입니다."));
        return modelRepository.findByBrand(brand).stream()
                .map(ExcavatorModelResponse::from)
                .toList();
    }
}
