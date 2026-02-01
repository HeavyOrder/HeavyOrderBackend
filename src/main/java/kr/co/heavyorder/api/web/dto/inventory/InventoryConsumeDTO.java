package kr.co.heavyorder.api.web.dto.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InventoryConsumeDTO(@NotNull Long productId, @Positive Long consumeQuantity) {
}
