package kr.co.heavyorder.api.web.dto.driver;

import kr.co.heavyorder.api.infra.repository.NearbyRepairShop;

public record RepairShopListResponseDTO(
        Long id,
        String businessName,
        String address,
        String phoneNumber,
        double distanceKm,
        boolean isFavorite
) {
    public static RepairShopListResponseDTO from(NearbyRepairShop shop, boolean isFavorite) {
        double distanceKm = shop.getDistanceMeters() / 1000.0;
        return new RepairShopListResponseDTO(
                shop.getId(),
                shop.getBusinessName(),
                shop.getAddress(),
                shop.getPhoneNumber(),
                Math.round(distanceKm * 10.0) / 10.0,
                isFavorite
        );
    }
}
