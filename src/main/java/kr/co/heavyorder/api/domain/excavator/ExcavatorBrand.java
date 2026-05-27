package kr.co.heavyorder.api.domain.excavator;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "excavator_brands")
public class ExcavatorBrand extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "brand_id")
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_en", nullable = false, unique = true)
    private String nameEn;

    private String alias;

    @Builder
    public ExcavatorBrand(String name, String nameEn, String alias) {
        this.name = name;
        this.nameEn = nameEn;
        this.alias = alias;
    }
}
