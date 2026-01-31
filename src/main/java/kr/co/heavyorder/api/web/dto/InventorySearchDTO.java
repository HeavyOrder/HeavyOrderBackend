package kr.co.heavyorder.api.web.dto;

import lombok.Value;

@Value
public class InventorySearchDTO {
    String partName;
    Long stock;
}
