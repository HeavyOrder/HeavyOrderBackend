package kr.co.heavyorder.api.web.dto.product;

import kr.co.heavyorder.api.domain.member.Member;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PartRegisterDTO {
    private Member member;
    private String name;
    private String description;
    private BigDecimal price;
}
