package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.inventory.Inventory;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.infra.repository.InventoryRepository;
import kr.co.heavyorder.api.web.dto.inventory.InventoryConsumeDTO;
import kr.co.heavyorder.api.web.dto.inventory.InventoryResponseDTO;
import kr.co.heavyorder.api.web.dto.inventory.InventoryRestockDTO;
import kr.co.heavyorder.api.web.dto.inventory.InventorySearchDTO;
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
    public boolean deductPartFromMyInventory(Member member, Long productId, InventoryConsumeDTO consumeDTO) {
        Inventory product = inventoryRepository.findById(productId).orElseThrow(() -> new ResourceNotFound("존재하지 않는 상품입니다."));
        if (!product.getRepairShop().getId().equals(member.getId()))
            throw new UnauthorizedException("권한이 없습니다.");
        if (product.getQuantity() - consumeDTO.consumeQuantity() < 0)
            throw new WrongRequestException("보유 수량보다 많이 출고할 수 없습니다.");
        product.deductQuantity(consumeDTO.consumeQuantity());
        return product.getSafetyQuantity() != null && product.getQuantity() <= product.getSafetyQuantity();
    }

    @Transactional
    public void addPartToMyInventory(Member member, Long productId, InventoryRestockDTO restockDTO) {
        Inventory product = inventoryRepository.findById(productId).orElseThrow(() -> new ResourceNotFound("존재하지 않는 상품입니다."));
        if (!product.getRepairShop().getId().equals(member.getId()))
            throw new UnauthorizedException("권한이 없습니다.");
        product.addQuantity(restockDTO.restockQuantity());
    }
}
