package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.reservation.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findReservationByRepairShopId(Long repairShopId);
    List<Reservation> findReservationByDriverId(Long driverId);
    List<Reservation> findReservationByRepairShopIdAndDriverId(Long repairShopId, Long driverId);
}
