package kr.co.heavyorder.api.web.dto.member;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CustomerDTO {
    @NotEmpty
    private String name;
    private String phoneNumber;
}
