package kr.co.heavyorder.api.web.dto;

import kr.co.heavyorder.api.domain.product.Product;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class OrderDTO {
    Product product;
    Long quantity;
    String phoneNumber;
    String address;
}
