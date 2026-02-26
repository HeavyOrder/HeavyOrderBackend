package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.inventory.Inventory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    @EntityGraph(attributePaths = {"repairShop", "product"})
    List<Inventory> findByRepairShopId(Long repairShopId);
    @EntityGraph(attributePaths = {"repairShop", "product"})
    Optional<Inventory> findByRepairShopIdAndProductId(Long repairShopId, Long productId);
    @EntityGraph(attributePaths = {"repairShop", "product"})
    List<Inventory> findByRepairShopIdAndQuantityGreaterThan(Long repairShopId, Long stock);

    @Query("SELECT i FROM Inventory i " +
            "JOIN FETCH i.product p " +
            "WHERE p.name LIKE %:keyword% " +
            "AND i.repairShop.id = :memberId ")
    List<Inventory> searchMyPartsByName(@Param("memberId") Long memberId, @Param("keyword") String keyword);
}
