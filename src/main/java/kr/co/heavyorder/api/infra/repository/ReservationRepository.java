package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.excavator.ExcavatorBrand;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    @Query("""
            SELECT COUNT(DISTINCT r.driver.id) FROM Reservation r
            WHERE r.repairShop.id = :shopId
              AND r.driver.excavatorModel.brand = :brand
              AND r.reservationStatus = :status
              AND r.driver.deleted = false
            """)
    long countDistinctDriversByRepairShopAndBrand(
            @Param("shopId") Long shopId,
            @Param("brand") ExcavatorBrand brand,
            @Param("status") ReservationStatus status
    );

    // 예약 생성 푸시 대상(공업사 ID, 기사 전화번호)을 DTO로 한 번에 조회한다
    @Query("""
            SELECT new kr.co.heavyorder.api.infra.repository.ReservationPushTarget(r.repairShop.id, d.phoneNumber)
            FROM Reservation r JOIN r.driver d
            WHERE r.id = :reservationId
            """)
    Optional<ReservationPushTarget> findPushTargetById(@Param("reservationId") Long reservationId);
}
