package kr.co.heavyorder.api.web.dto.driver;

import kr.co.heavyorder.api.domain.member.Member;

public record RepairShopDetailResponseDTO(
        Long id,
        String businessName,
        String address,
        String phoneNumber,
        Double latitude,
        Double longitude,
        boolean isFavorite,
        long sameBrandDriverCount
) {
    public static RepairShopDetailResponseDTO from(Member shop, boolean isFavorite, long sameBrandDriverCount) {
        return new RepairShopDetailResponseDTO(
                shop.getId(),
                shop.getBusinessName(),
                shop.getAddress(),
                shop.getPhoneNumber(),
                shop.getLatitude(),
                shop.getLongitude(),
                isFavorite,
                sameBrandDriverCount
        );
    }
}
