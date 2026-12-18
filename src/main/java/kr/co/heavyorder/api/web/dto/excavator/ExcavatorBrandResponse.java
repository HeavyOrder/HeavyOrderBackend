package kr.co.heavyorder.api.web.dto.excavator;

import kr.co.heavyorder.api.domain.excavator.ExcavatorBrand;

public record ExcavatorBrandResponse(Long id, String name, String nameEn, String alias) {
    public static ExcavatorBrandResponse from(ExcavatorBrand brand) {
        return new ExcavatorBrandResponse(brand.getId(), brand.getName(), brand.getNameEn(), brand.getAlias());
    }
}
