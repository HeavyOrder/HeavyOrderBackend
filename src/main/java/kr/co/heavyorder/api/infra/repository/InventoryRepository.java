package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.inventory.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByRepairShopId(Long repairShopId);
    Optional<Inventory> findByRepairShopIdAndProductId(Long repairShopId, Long productId);
}
