package kr.co.heavyorder.api.domain.favorite;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "repair_shop_favorites",
        uniqueConstraints = @UniqueConstraint(columnNames = {"driver_id", "shop_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RepairShopFavorite extends BaseTimeEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Member driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Member repairShop;

    public static RepairShopFavorite of(Member driver, Member repairShop) {
        RepairShopFavorite favorite = new RepairShopFavorite();
        favorite.driver = driver;
        favorite.repairShop = repairShop;
        return favorite;
    }
}
