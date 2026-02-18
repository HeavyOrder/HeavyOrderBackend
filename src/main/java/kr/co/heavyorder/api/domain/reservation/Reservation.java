package kr.co.heavyorder.api.domain.reservation;

import jakarta.persistence.*;
import kr.co.heavyorder.api.domain.common.BaseTimeEntity;
import kr.co.heavyorder.api.domain.member.Member;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "reservations")
public class Reservation extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Member driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Member repairShop;

    @Column(nullable = false)
    private LocalDateTime reservationTime;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus reservationStatus;

    private String memo;

    @Builder
    public Reservation(Member driver, Member repairShop, LocalDateTime reservationTime, ReservationStatus reservationStatus, String memo) {
        this.driver = driver;
        this.repairShop = repairShop;
        this.reservationTime = reservationTime;
        this.reservationStatus = reservationStatus;
        this.memo = memo;
    }

    public void updateReservationStatus (ReservationStatus reservationStatus) {
        this.reservationStatus = reservationStatus;
    }
}
