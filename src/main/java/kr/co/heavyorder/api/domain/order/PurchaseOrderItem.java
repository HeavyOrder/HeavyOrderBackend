package kr.co.heavyorder.api.domain.order;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.product.Product;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "purchase_order_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_poi_order_product",
                columnNames = {"order_id", "product_id"}
        ))
public class PurchaseOrderItem extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Long quantity;

    @Column(nullable = false)
    private BigDecimal unitPriceSnapshot;

    public void setPurchaseOrder(PurchaseOrder purchaseOrder) {
        this.purchaseOrder = purchaseOrder;
    }

    @Builder
    public PurchaseOrderItem(Product product, Long quantity, BigDecimal unitPriceSnapshot) {
        this.product = product;
        this.quantity = quantity;
        this.unitPriceSnapshot = unitPriceSnapshot;
    }
}
