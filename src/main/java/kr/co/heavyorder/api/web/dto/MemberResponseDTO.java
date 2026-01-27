package kr.co.heavyorder.api.web.dto;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MemberResponseDTO {
    private String email;
    private RoleType role;
    private String phoneNumber;
    private String businessName;

    public static MemberResponseDTO from(Member member) {
        return new MemberResponseDTO(member.getEmail(), member.getRole(), member.getPhoneNumber(), member.getBusinessName());
    }
}
