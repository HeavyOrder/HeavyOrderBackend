package kr.co.heavyorder.api.domain.maintenance;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "maintenance_histories")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaintenanceHistory extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "excavator_model_id", nullable = false)
    private ExcavatorModel excavatorModel;

    @Column(nullable = false)
    private String partCode;

    @Column(nullable = false)
    private String partName;

    @Column(nullable = false)
    private LocalDateTime replacedAt;

    private String note;

    @Builder
    public MaintenanceHistory(Member member, ExcavatorModel excavatorModel, String partCode, String partName, LocalDateTime replacedAt, String note) {
        this.member = member;
        this.excavatorModel = excavatorModel;
        this.partCode = partCode;
        this.partName = partName;
        this.replacedAt = replacedAt;
        this.note = note;
    }
}
