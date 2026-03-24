package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.member.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @EntityGraph(attributePaths = {"driver", "repairShop"})
    List<Customer> findCustomerByRepairShopId(Long repairShopId);

    boolean existsByRepairShopIdAndDriverId(Long repairShopId, Long driverId);
}
