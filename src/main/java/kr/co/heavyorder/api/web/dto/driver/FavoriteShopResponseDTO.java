package kr.co.heavyorder.api.web.dto.driver;

import kr.co.heavyorder.api.domain.member.Member;

public record FavoriteShopResponseDTO(
        Long id,
        String businessName,
        String address,
        String phoneNumber
) {
    public static FavoriteShopResponseDTO from(Member shop) {
        return new FavoriteShopResponseDTO(
                shop.getId(),
                shop.getBusinessName(),
                shop.getAddress(),
                shop.getPhoneNumber()
        );
    }
}
