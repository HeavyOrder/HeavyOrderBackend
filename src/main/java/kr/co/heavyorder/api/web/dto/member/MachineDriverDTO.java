package kr.co.heavyorder.api.web.dto.member;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MachineDriverDTO extends MemberDTO {
    private Double latitude;
    private Double longitude;
}
