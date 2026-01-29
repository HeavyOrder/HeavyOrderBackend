package kr.co.heavyorder.api.web.dto.product;

import lombok.Data;

@Data
public class ProductSearchDTO {
    private String keyword;
    private String supplier;
}
