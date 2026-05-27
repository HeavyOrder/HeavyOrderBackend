package kr.co.heavyorder.api.web.dto.member;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;

public record MemberResponseDTO(
        String email,
        RoleType roleType,
        String phoneNumber,
        String businessName,
        Long excavatorModelId,
        String excavatorModelName,
        String excavatorBrandName
) {
    public static MemberResponseDTO from(Member member) {
        var model = member.getExcavatorModel();
        return new MemberResponseDTO(
                member.getEmail(),
                member.getRole(),
                member.getPhoneNumber(),
                member.getBusinessName(),
                model != null ? model.getId() : null,
                model != null ? model.getName() : null,
                model != null ? model.getBrand().getName() : null
        );
    }
}