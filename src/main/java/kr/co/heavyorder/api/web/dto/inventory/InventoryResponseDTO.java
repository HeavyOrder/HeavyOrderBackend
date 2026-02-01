package kr.co.heavyorder.api.web.dto.inventory;

import kr.co.heavyorder.api.domain.inventory.Inventory;

public record InventoryResponseDTO(Long inventoryId, String productName, Long stock) {
    public static InventoryResponseDTO from(Inventory inventory) {
        return new InventoryResponseDTO(inventory.getId(), inventory.getProduct().getName(), inventory.getQuantity());
    }
}
