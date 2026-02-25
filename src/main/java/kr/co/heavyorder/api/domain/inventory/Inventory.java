package kr.co.heavyorder.api.domain.inventory;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.product.Product;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "inventories",
    uniqueConstraints = @UniqueConstraint(
            name = "uk_shop_product",
            columnNames = {"shop_id", "product_id"}
    )
)
public class Inventory extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Member repairShop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Long quantity;

    private Long safetyQuantity;

    @Builder
    public Inventory(Member repairShop, Product product, Long quantity, Long safetyQuantity) {
        this.repairShop = repairShop;
        this.product = product;
        this.quantity = quantity;
        this.safetyQuantity = safetyQuantity;
    }

    public void deductQuantity(Long quantity) {
        this.quantity -= quantity;
    }

    public void addQuantity(Long quantity) {
        this.quantity += quantity;
    }
}
