package kr.co.heavyorder.api.web.dto;

import java.math.BigDecimal;

public record PartResponseDTO(String supplier, String name, String description, BigDecimal price) {
    public static PartResponseDTO of(String supplier, String name, String description, BigDecimal price) {
        return new PartResponseDTO(supplier, name, description, price);
    }
}
