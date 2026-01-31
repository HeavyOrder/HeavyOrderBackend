package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.inventory.Inventory;
import kr.co.heavyorder.api.infra.repository.InventoryRepository;
import kr.co.heavyorder.api.web.dto.InventoryResponseDTO;
import kr.co.heavyorder.api.web.dto.InventorySearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public List<Inventory> getAllMyParts(Long memberId) {
        return inventoryRepository.findByRepairShopId(memberId);
    }

    public List<InventoryResponseDTO> searchMyParts(Long memberId, InventorySearchDTO searchDTO) {
        List<Inventory> inventoryList;
        if (StringUtils.hasText(searchDTO.getPartName())) {
            inventoryList = inventoryRepository.searchMyPartsByName(memberId, searchDTO.getPartName());
        } else if (searchDTO.getStock() != null) {
            inventoryList = inventoryRepository.findByRepairShopIdAndQuantityGreaterThan(memberId, searchDTO.getStock());
        } else {
            inventoryList = getAllMyParts(memberId);
        }

        return inventoryList.stream()
                .map(InventoryResponseDTO::from)
                .toList();
    }

    @Transactional
    public void deletePartFromMyInventory(Long memberId, Long productId) {
        inventoryRepository.deleteByRepairShopIdAndProductId(memberId, productId);
    }
}
