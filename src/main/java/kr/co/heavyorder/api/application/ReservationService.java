package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.event.ReservationCompletedEvent;
import kr.co.heavyorder.api.domain.event.ReservationCreatedEvent;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.ReservationRepository;
import kr.co.heavyorder.api.web.dto.reservation.ReservationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher publisher;

    public Long registryReservation(Member driver, ReservationDTO reservation) {
        Member repairShop = memberRepository.findById(reservation.getRepairShopId())
                .orElseThrow(() -> new ResourceNotFound("공업사 정보가 없습니다."));

        boolean isDuplicate = reservationRepository.existsByRepairShopIdAndReservationTimeAndReservationStatusIn(
                repairShop.getId(), reservation.getTime(),
                List.of(ReservationStatus.PENDING, ReservationStatus.APPROVED)
        );
        if (isDuplicate)
            throw new WrongRequestException("해당 시간대는 이미 예약이 있습니다.");

        Reservation rs = Reservation.builder()
                .reservationTime(reservation.getTime())
                .reservationStatus(ReservationStatus.PENDING)
                .driver(driver)
                .repairShop(repairShop)
                .memo(reservation.getMemo())
                .build();
        reservationRepository.save(rs);

        // 공업사에게 새 예약 알림 (PushNotificationService가 이벤트 리스닝)
        publisher.publishEvent(new ReservationCreatedEvent(rs.getId()));

        return rs.getId();
    }

    //공업사가 자신의 예약 목록 조회
    public List<Reservation> getShopReservations(Member shop) {
        return reservationRepository.findReservationByRepairShopId(shop.getId());
    }

    //기사가 자신의 예약 목록 조회
    public List<Reservation> getDriverReservations(Member driver) {
        return reservationRepository.findReservationByDriverId(driver.getId());
    }

    //공업사가 특정 고객의 예약 목록 조회
    public List<Reservation> getShopCustomerReservations(Member shop, Long driverId) {
        return reservationRepository.findReservationByRepairShopIdAndDriverId(shop.getId(), driverId);
    }

    //id로 예약 조회
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ResourceNotFound("예약 정보가 존재하지 않습니다."));
    }

    //공업사가 날짜별 예약 목록 조회
    @Transactional(readOnly = true)
    public List<Reservation> getShopReservationsByDate(Member shop, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        return reservationRepository.findByRepairShopIdAndReservationTimeBetween(shop.getId(), start, end);
    }

    //예약 상태 변경
    public void changeStatusReservation(Long id, ReservationStatus status, Member loginMember) {
        Reservation reservation = reservationRepository.findById(id).orElseThrow(() -> new ResourceNotFound("예약 정보가 존재하지 않습니다."));
        if (loginMember.getRole() == RoleType.REPAIR_SHOP) {
            if (!loginMember.getId().equals(reservation.getRepairShop().getId()))
                throw new UnauthorizedException("변경 권한이 없습니다.");
        } else if (loginMember.getRole() == RoleType.DRIVER){
            if (!loginMember.getId().equals(reservation.getDriver().getId()))
                throw new UnauthorizedException("변경 권한이 없습니다.");
        }
        ReservationStatus curStatus = reservation.getReservationStatus();
        if (curStatus == ReservationStatus.COMPLETED || curStatus == ReservationStatus.CANCELED)
            throw new WrongRequestException("이미 완료되었거나 취소된 주문이라 변경 불가능합니다.");
        reservation.updateReservationStatus(status);
        if (status == ReservationStatus.COMPLETED) {
            publisher.publishEvent(new ReservationCompletedEvent(reservation));
        }
    }
}
