package kr.co.heavyorder.api.web.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PartRegisterDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String description;
    @Min(0)
    private BigDecimal price;
}
