package kr.co.heavyorder.api.web.dto.inventory;

import lombok.Value;

@Value
public class InventorySearchDTO {
    String partName;
    Long stock;
}
