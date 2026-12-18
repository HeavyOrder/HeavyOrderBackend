package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.common.GeoUtils;
import kr.co.heavyorder.api.domain.favorite.RepairShopFavorite;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.domain.reservation.ReservationStatus;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.RepairShopFavoriteRepository;
import kr.co.heavyorder.api.infra.repository.ReservationRepository;
import kr.co.heavyorder.api.web.dto.driver.AvailableSlotResponseDTO;
import kr.co.heavyorder.api.web.dto.driver.FavoriteShopResponseDTO;
import kr.co.heavyorder.api.web.dto.driver.RepairShopDetailResponseDTO;
import kr.co.heavyorder.api.web.dto.driver.RepairShopListResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DriverService {

    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final RepairShopFavoriteRepository favoriteRepository;

    public List<RepairShopListResponseDTO> findNearbyRepairShops(Member driver, double lat, double lng, double radiusKm) {
        Set<Long> favoriteShopIds = favoriteRepository.findByDriverId(driver.getId()).stream()
                .map(f -> f.getRepairShop().getId())
                .collect(Collectors.toSet());

        return memberRepository.findByRoleAndDeletedFalse(RoleType.REPAIR_SHOP).stream()
                .filter(shop -> shop.getLatitude() != null && shop.getLongitude() != null)
                .map(shop -> Map.entry(shop, GeoUtils.calculateDistance(lat, lng, shop.getLatitude(), shop.getLongitude())))
                .filter(e -> e.getValue() <= radiusKm)
                .sorted(Map.Entry.comparingByValue())
                .map(e -> RepairShopListResponseDTO.from(e.getKey(), e.getValue(), favoriteShopIds.contains(e.getKey().getId())))
                .toList();
    }

    public RepairShopDetailResponseDTO getRepairShopDetail(Long shopId, Member driver) {
        Member shop = memberRepository.findById(shopId)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFound("공업사 정보가 없습니다."));
        if (shop.getRole() != RoleType.REPAIR_SHOP)
            throw new ResourceNotFound("공업사 정보가 없습니다.");

        boolean isFavorite = favoriteRepository.existsByDriverIdAndRepairShopId(driver.getId(), shopId);

        long sameBrandDriverCount = 0;
        if (driver.getExcavatorModel() != null) {
            sameBrandDriverCount = reservationRepository.countDistinctDriversByRepairShopAndBrand(
                    shopId,
                    driver.getExcavatorModel().getBrand(),
                    ReservationStatus.COMPLETED
            );
        }

        return RepairShopDetailResponseDTO.from(shop, isFavorite, sameBrandDriverCount);
    }

    @Transactional
    public void addFavorite(Member driver, Long shopId) {
        if (favoriteRepository.existsByDriverIdAndRepairShopId(driver.getId(), shopId)) {
            return;
        }
        Member shop = memberRepository.findById(shopId)
                .filter(m -> !m.isDeleted() && m.getRole() == RoleType.REPAIR_SHOP)
                .orElseThrow(() -> new ResourceNotFound("공업사 정보가 없습니다."));
        favoriteRepository.save(RepairShopFavorite.of(driver, shop));
    }

    @Transactional
    public void removeFavorite(Member driver, Long shopId) {
        if (!favoriteRepository.existsByDriverIdAndRepairShopId(driver.getId(), shopId)) {
            throw new WrongRequestException("즐겨찾기에 등록되지 않은 공업사입니다.");
        }
        favoriteRepository.deleteByDriverIdAndRepairShopId(driver.getId(), shopId);
    }

    public List<FavoriteShopResponseDTO> getFavoriteShops(Member driver) {
        return favoriteRepository.findByDriverId(driver.getId()).stream()
                .map(f -> FavoriteShopResponseDTO.from(f.getRepairShop()))
                .toList();
    }

    // 운영시간 09:00 ~ 17:00 (1시간 단위 9슬롯)
    // PENDING/APPROVED 상태 예약만 불가 처리, CANCELED는 슬롯 재오픈
    public List<AvailableSlotResponseDTO> getAvailableSlots(Long shopId, LocalDate date) {
        Member shop = memberRepository.findById(shopId)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFound("공업사 정보가 없습니다."));
        if (shop.getRole() != RoleType.REPAIR_SHOP)
            throw new ResourceNotFound("공업사 정보가 없습니다.");

        LocalDateTime start = date.atTime(9, 0);
        LocalDateTime end = date.atTime(18, 0);

        Set<LocalDateTime> bookedSlots = reservationRepository
                .findByRepairShopIdAndReservationTimeBetween(shopId, start, end.minusSeconds(1))
                .stream()
                .filter(r -> r.getReservationStatus() == ReservationStatus.PENDING
                        || r.getReservationStatus() == ReservationStatus.APPROVED)
                .map(Reservation::getReservationTime)
                .collect(Collectors.toSet());

        List<AvailableSlotResponseDTO> slots = new ArrayList<>();
        LocalDateTime slot = start;
        while (slot.isBefore(end)) {
            slots.add(new AvailableSlotResponseDTO(slot, !bookedSlots.contains(slot)));
            slot = slot.plusHours(1);
        }
        return slots;
    }
}
