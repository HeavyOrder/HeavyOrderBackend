package kr.co.heavyorder.api.web.dto.member;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MachineDriverDTO extends MemberDTO {
    private Double latitude;
    private Double longitude;

    @NotNull
    private Long excavatorModelId;
}
