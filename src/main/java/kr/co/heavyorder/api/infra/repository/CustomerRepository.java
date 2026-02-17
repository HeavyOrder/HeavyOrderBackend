package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.member.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findCustomerByRepairShopId(Long repairShopId);
}
