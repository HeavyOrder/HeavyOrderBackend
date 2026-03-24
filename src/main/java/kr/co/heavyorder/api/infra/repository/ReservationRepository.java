package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @EntityGraph(attributePaths = {"driver", "repairShop"})
    List<Reservation> findReservationByRepairShopId(Long repairShopId);
    @EntityGraph(attributePaths = {"driver", "repairShop"})
    List<Reservation> findReservationByDriverId(Long driverId);
    @EntityGraph(attributePaths = {"driver", "repairShop"})
    List<Reservation> findReservationByRepairShopIdAndDriverId(Long repairShopId, Long driverId);

    boolean existsByRepairShopIdAndReservationTimeAndReservationStatusIn(
            Long repairShopId,
            LocalDateTime reservationTime,
            List<ReservationStatus> statuses
    );

    @EntityGraph(attributePaths = {"driver", "repairShop"})
    List<Reservation> findByRepairShopIdAndReservationTimeBetween(
            Long repairShopId,
            LocalDateTime start,
            LocalDateTime end
    );
}
