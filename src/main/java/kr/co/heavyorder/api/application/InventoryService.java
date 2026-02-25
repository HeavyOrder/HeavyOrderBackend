package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.event.OrderEvent;
import kr.co.heavyorder.api.domain.inventory.Inventory;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.infra.repository.InventoryRepository;
import kr.co.heavyorder.api.infra.repository.ProductRepository;
import kr.co.heavyorder.api.web.dto.inventory.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Inventory> getAllMyParts(Long memberId) {
        return inventoryRepository.findByRepairShopId(memberId);
    }

    //내 재고 검색
    @Transactional(readOnly = true)
    public List<Inventory> searchMyParts(Long memberId, InventorySearchDTO searchDTO) {
        List<Inventory> inventoryList;
        if (StringUtils.hasText(searchDTO.getPartName())) {
            inventoryList = inventoryRepository.searchMyPartsByName(memberId, searchDTO.getPartName());
        } else if (searchDTO.getStock() != null) {
            inventoryList = inventoryRepository.findByRepairShopIdAndQuantityGreaterThan(memberId, searchDTO.getStock());
        } else {
            inventoryList = getAllMyParts(memberId);
        }

        return inventoryList;
    }

    // 재고 만들기 메서드
    public Long makeNewInventory(Member shop, InventoryMakeDTO makeDTO) {
        Product product = productRepository.findById(makeDTO.productId()).orElseThrow(() -> new ResourceNotFound("상품 정보가 없습니다."));
        Inventory inventory = Inventory.builder()
                .repairShop(shop).product(product).quantity(makeDTO.initQuantity()).safetyQuantity(makeDTO.safetyQuantity()).build();
        Inventory newInventory = inventoryRepository.save(inventory);
        return newInventory.getId();
    }

    // 재고 출고 메서드
    public boolean deductPartFromMyInventory(Member member, Long inventoryId, InventoryConsumeDTO consumeDTO) {
        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow(() -> new ResourceNotFound("존재하지 않는 재고입니다."));
        if (!inventory.getRepairShop().getId().equals(member.getId()))
            throw new UnauthorizedException("권한이 없습니다.");
        if (inventory.getQuantity() - consumeDTO.consumeQuantity() < 0)
            throw new WrongRequestException("보유 수량보다 많이 출고할 수 없습니다.");
        inventory.deductQuantity(consumeDTO.consumeQuantity());
        return inventory.getSafetyQuantity() != null && inventory.getQuantity() <= inventory.getSafetyQuantity();
    }

    // 재고 입고 메서드
    public void addPartToMyInventory(Member member, Long inventoryId, InventoryRestockDTO restockDTO) {
        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow(() -> new ResourceNotFound("존재하지 않는 재고입니다."));
        if (!inventory.getRepairShop().getId().equals(member.getId()))
            throw new UnauthorizedException("권한이 없습니다.");
        inventory.addQuantity(restockDTO.restockQuantity());
    }

    // 주문 배송 완료 시 입고 처리
    @EventListener(OrderEvent.class)
    public void addInventoryShippedProduct(OrderEvent event) {
        PurchaseOrder order = event.order();
        order.getItems()
                .forEach(item -> {
                    inventoryRepository.findByRepairShopIdAndProductId(order.getBuyer().getId(), item.getProduct().getId())
                            .ifPresentOrElse(inventory ->
                                    inventory.addQuantity(item.getQuantity()),
                                    () -> makeNewInventory(order.getBuyer(), new InventoryMakeDTO(item.getProduct().getId(), item.getQuantity(), null))
                            );
                });
    }
}
