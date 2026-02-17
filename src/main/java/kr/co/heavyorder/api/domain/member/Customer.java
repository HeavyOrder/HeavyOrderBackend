package kr.co.heavyorder.api.domain.member;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "customers")
public class Customer extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long id;
    @Column(nullable = false)
    private String name;
    private String phoneNumber;

    public void changeName(String name) {
        this.name = name;
    }

    public void changePhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Member repairShop;

    @Builder
    public Customer(String name, String phoneNumber, Member repairShop) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.repairShop = repairShop;
    }
}
