package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.inventory.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByRepairShopId(Long repairShopId);
    Optional<Inventory> findByRepairShopIdAndProductId(Long repairShopId, Long productId);
    List<Inventory> findByRepairShopIdAndQuantityGreaterThan(Long repairShopId, Long stock);

    @Query("SELECT i FROM Inventory i " +
            "JOIN FETCH i.product p " +
            "WHERE p.name LIKE %:keyword% " +
            "AND i.repairShop.id = :memberId ")
    List<Inventory> searchMyPartsByName(@Param("memberId") Long memberId, @Param("keyword") String keyword);

    void deleteByRepairShopIdAndProductId(Long repairShopId, Long productId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Inventory i SET i.quantity = i.quantity - :consumeQuantity WHERE i.repairShop.id = :repairShopId AND i.product.id = :productId " +
            "AND i.quantity - :consumeQuantity >= 0")
    int deductQuantityFromInventory(@Param("repairShopId") Long repairShopId, @Param("productId") Long productId, @Param("consumeQuantity") Long consumeQuantity);
}
