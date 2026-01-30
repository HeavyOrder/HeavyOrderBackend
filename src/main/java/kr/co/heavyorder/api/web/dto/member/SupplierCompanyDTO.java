package kr.co.heavyorder.api.web.dto.member;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SupplierCompanyDTO extends MemberDTO {
    @NotBlank
    private String businessName;
    @NotBlank
    private String businessNumber;
    @NotBlank
    private String address;
}
