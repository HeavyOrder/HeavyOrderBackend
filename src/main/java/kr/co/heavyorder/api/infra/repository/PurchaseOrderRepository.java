package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByBuyerId(Long buyerId);
    @Query("SELECT o FROM PurchaseOrder o " +
            "JOIN FETCH o.buyer " +
            "JOIN FETCH o.supplier " +
            "WHERE o.supplier.id = :supplierId " +
            "ORDER BY o.createdAt DESC")
    List<PurchaseOrder> findBySupplierId(@Param("supplierId") Long supplierId);
}
