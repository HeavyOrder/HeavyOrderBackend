package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @EntityGraph(attributePaths = {"buyer", "supplier"})
    List<PurchaseOrder> findByBuyerId(Long buyerId);

    @EntityGraph(attributePaths = {"buyer", "supplier"})
    List<PurchaseOrder> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);
}
