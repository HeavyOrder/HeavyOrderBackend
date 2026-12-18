package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.favorite.RepairShopFavorite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairShopFavoriteRepository extends JpaRepository<RepairShopFavorite, Long> {

    boolean existsByDriverIdAndRepairShopId(Long driverId, Long shopId);

    void deleteByDriverIdAndRepairShopId(Long driverId, Long shopId);

    @EntityGraph(attributePaths = {"repairShop"})
    List<RepairShopFavorite> findByDriverId(Long driverId);
}
