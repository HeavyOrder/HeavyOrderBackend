package kr.co.heavyorder.api.web.dto;

import lombok.Data;

@Data
public class ProductSearchDTO {
    private String keyword;
    private String supplier;
}
