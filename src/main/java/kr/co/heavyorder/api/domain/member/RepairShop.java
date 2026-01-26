package kr.co.heavyorder.api.domain.member;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

//@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "repair_shops")
public class RepairShop extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shop_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, unique = true)
    private Member member;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false, unique = true)
    private String businessNumber;

    private String address;

    @Builder
    public RepairShop(Member member, String businessName, String businessNumber, String address) {
        this.member = member;
        this.businessName = businessName;
        this.businessNumber = businessNumber;
        this.address = address;
    }
}
