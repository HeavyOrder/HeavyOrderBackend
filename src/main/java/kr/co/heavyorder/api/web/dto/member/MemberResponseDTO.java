package kr.co.heavyorder.api.web.dto.member;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;

public record MemberResponseDTO(String email, RoleType roleType, String phoneNumber, String businessName) {
    public static MemberResponseDTO from(Member member) {
        return new MemberResponseDTO(member.getEmail(), member.getRole(), member.getPhoneNumber(), member.getBusinessName());
    }
}