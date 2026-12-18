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
@Table(
        name = "excavator_models",
        uniqueConstraints = @UniqueConstraint(columnNames = {"brand_id", "name"})
)
public class ExcavatorModel extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "model_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brand_id", nullable = false)
    private ExcavatorBrand brand;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExcavatorModelType type;

    @Column(name = "ton_weight", nullable = false)
    private Double tonWeight;

    @Enumerated(EnumType.STRING)
    @Column(name = "size_category", nullable = false)
    private ExcavatorSizeCategory sizeCategory;

    private String note;

    @Column(name = "maintenance_rules", columnDefinition = "LONGTEXT")
    private String maintenanceRules;

    @Builder
    public ExcavatorModel(ExcavatorBrand brand, String name, ExcavatorModelType type,
                          Double tonWeight, ExcavatorSizeCategory sizeCategory,
                          String note, String maintenanceRules) {
        this.brand = brand;
        this.name = name;
        this.type = type;
        this.tonWeight = tonWeight;
        this.sizeCategory = sizeCategory;
        this.note = note;
        this.maintenanceRules = maintenanceRules;
    }
}
