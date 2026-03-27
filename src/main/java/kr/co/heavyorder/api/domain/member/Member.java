package kr.co.heavyorder.api.domain.member;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import lombok.*;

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

    @Column(unique = true)
    private String businessNumber;

    private String address;

    private Double latitude;

    private Double longitude;

    @Builder
    public Member(String email, String password, RoleType role, String phoneNumber, String businessName, String businessNumber, String address, Double latitude, Double longitude) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.phoneNumber = phoneNumber;
        this.businessName = businessName;
        this.businessNumber = businessNumber;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
