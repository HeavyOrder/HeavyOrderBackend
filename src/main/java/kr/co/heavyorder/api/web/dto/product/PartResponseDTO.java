package kr.co.heavyorder.api.web.dto.product;

import kr.co.heavyorder.api.domain.product.Product;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PartResponseDTO {
    private Long id;
    private String supplier;
    private String name;
    private BigDecimal price;
    private String imageUrl;

    public static PartResponseDTO of(Long id, String supplier, String name, BigDecimal price, String imageUrl) {
        return new PartResponseDTO(id, supplier, name, price, imageUrl);
    }

    public static PartResponseDTO from(Product product) {
        return new PartResponseDTO(product.getId(), product.getSupplier().getBusinessName(), product.getName(), product.getPrice(), product.getImageUrl());
    }
}