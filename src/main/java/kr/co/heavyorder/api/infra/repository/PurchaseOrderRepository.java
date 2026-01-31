package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderFlatDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByBuyerId(Long buyerId);

    @Query("SELECT DISTINCT po FROM PurchaseOrder po " +
           "JOIN FETCH po.items poi " +
           "JOIN FETCH poi.product p " +
           "WHERE p.supplier.id = :supplierId")
    List<PurchaseOrder> findBySupplierId(@Param("supplierId") Long supplierId);

    @Query("SELECT new kr.co.heavyorder.api.web.dto.order.supplier.SupplierOrderFlatDTO(" +
            "po.id, po.orderStatus, po.createdAt, po.receiverName, po.phoneNumber, po.address, " +
            "p.id, p.name, poi.unitPriceSnapshot, poi.quantity) " +
            "FROM PurchaseOrder po " +
            "JOIN po.items poi " +
            "JOIN poi.product p " +
            "WHERE p.supplier.id = :supplierId " +
            "ORDER BY po.createdAt DESC")
    List<SupplierOrderFlatDTO> findSupplierOrdersBySupplierId(@Param("supplierId") Long supplierId);
}
