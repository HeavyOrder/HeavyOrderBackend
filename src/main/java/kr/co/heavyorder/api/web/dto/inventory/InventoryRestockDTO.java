package kr.co.heavyorder.api.web.dto.inventory;

import jakarta.validation.constraints.Positive;

public record InventoryRestockDTO(@Positive Long restockQuantity) {
}
