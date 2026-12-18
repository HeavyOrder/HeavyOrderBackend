package kr.co.heavyorder.api.web.dto.excavator;

import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;

public record ExcavatorModelResponse(
        Long id,
        Long brandId,
        String brandName,
        String name,
        String type,
        Double tonWeight,
        String sizeCategory,
        String note
) {
    public static ExcavatorModelResponse from(ExcavatorModel model) {
        return new ExcavatorModelResponse(
                model.getId(),
                model.getBrand().getId(),
                model.getBrand().getName(),
                model.getName(),
                model.getType().name(),
                model.getTonWeight(),
                model.getSizeCategory().name(),
                model.getNote()
        );
    }
}
