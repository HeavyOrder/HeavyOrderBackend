package kr.co.heavyorder.api.domain.member;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.common.GeoPoints;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "members")
public class Member extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long id;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role;

    @Column(nullable = false)
    private String phoneNumber;

    private String businessName;

    private String address;

    private Double latitude;

    private Double longitude;

    // 반경 검색용 위치. latitude/longitude와 항상 같은 값을 가지며 GeoPoints로만 만든다.
    // 로그인/회원가입 응답이 엔티티를 그대로 직렬화하므로 JSON에서는 제외한다.
    @JsonIgnore
    @Column(columnDefinition = "geography(Point, 4326)")
    private Point location;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "excavator_model_id")
    private ExcavatorModel excavatorModel;

    @Column(nullable = false)
    private boolean deleted = false;

    private LocalDateTime deletedAt;

    public void updateExcavatorModel(ExcavatorModel excavatorModel) {
        this.excavatorModel = excavatorModel;
    }

    public void withdraw() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.email = "deleted_" + this.id + "@withdrawn";
        this.password = "WITHDRAWN";
        this.phoneNumber = "000-0000-0000";
        this.businessName = null;
        this.address = null;
        this.latitude = null;
        this.longitude = null;
        this.location = null;
    }

    @Builder
    public Member(String email, String password, RoleType role, String phoneNumber, String businessName, String address, Double latitude, Double longitude) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.phoneNumber = phoneNumber;
        this.businessName = businessName;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.location = GeoPoints.of(latitude, longitude);
    }
}
