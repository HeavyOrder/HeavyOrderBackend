package kr.co.heavyorder.api.web.dto.product;

import kr.co.heavyorder.api.domain.product.Product;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class PartDetailResponseDTO extends PartResponseDTO {
    private String description;

    public PartDetailResponseDTO(Long id, String supplier, String name, BigDecimal price, String imageUrl, String description) {
        super(id, supplier, name, price, imageUrl);
        this.description = description;
    }

    public static PartDetailResponseDTO of(Long id, String supplier, String name, BigDecimal price, String imageUrl, String description) {
        return new PartDetailResponseDTO(id, supplier, name, price, imageUrl, description);
    }

    public static PartDetailResponseDTO from(Product product) {
        return new PartDetailResponseDTO(product.getId(), product.getSupplier().getBusinessName(), product.getName(), product.getPrice(), product.getImageUrl(), product.getDescription());
    }
}
