package kr.co.heavyorder.api.web.dto.driver;

import kr.co.heavyorder.api.domain.member.Member;

public record RepairShopDetailResponseDTO(
        Long id,
        String businessName,
        String businessNumber,
        String address,
        String phoneNumber,
        Double latitude,
        Double longitude
) {
    public static RepairShopDetailResponseDTO from(Member shop) {
        return new RepairShopDetailResponseDTO(
                shop.getId(),
                shop.getBusinessName(),
                shop.getBusinessNumber(),
                shop.getAddress(),
                shop.getPhoneNumber(),
                shop.getLatitude(),
                shop.getLongitude()
        );
    }
}
