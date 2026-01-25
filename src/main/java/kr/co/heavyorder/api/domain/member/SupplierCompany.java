package kr.co.heavyorder.api.domain.member;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "supplier_companies")
public class SupplierCompany extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, unique = true)
    private Member member;

    @Column(name = "company_name", nullable = false, unique = true)
    private String companyName;

    @Column(nullable = false, unique = true)
    private String businessNumber;

    @Builder
    public SupplierCompany(Member member, String companyName, String businessNumber) {
        this.member = member;
        this.companyName = companyName;
        this.businessNumber = businessNumber;
    }
}
