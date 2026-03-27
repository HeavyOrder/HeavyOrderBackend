package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.event.ReservationCompletedEvent;
import kr.co.heavyorder.api.domain.member.Customer;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.infra.repository.CustomerRepository;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.web.dto.member.CustomerDTO;
import kr.co.heavyorder.api.web.dto.member.CustomerUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public Long registerMyCustomer(Long repairShopId, CustomerDTO customerDTO) {
        Member repairShop = memberRepository.findById(repairShopId).orElseThrow(() -> new ResourceNotFound("사용자 정보가 적절하지 않습니다."));
        Customer save = customerRepository.save(Customer.builder().name(customerDTO.getName()).phoneNumber(customerDTO.getPhoneNumber()).repairShop(repairShop).build());
        return save.getId();
    }

    @Transactional
    public void updateMyCustomer(Long customerId, CustomerUpdateDTO customerDTO) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFound("고객 정보가 없습니다."));
        if (StringUtils.hasText(customerDTO.name())) {
            customer.changeName(customerDTO.name());
        }
        if (StringUtils.hasText(customerDTO.phoneNumber())) {
            customer.changePhoneNumber(customerDTO.phoneNumber());
        }
    }

    @Transactional
    public void deleteMyCustomer(Long customerId) {
        customerRepository.deleteById(customerId);
    }

    public List<Customer> getAllMyCustomer(Long repairShopId) {
        return customerRepository.findCustomerByRepairShopId(repairShopId);
    }

    public Customer findCustomer(Member shop, Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFound("고객 정보가 없습니다."));
        if (!customer.getRepairShop().getId().equals(shop.getId()))
            throw new UnauthorizedException("열람 권한이 없습니다.");
        return customer;
    }

    @Transactional
    @EventListener(ReservationCompletedEvent.class)
    public void registerDriverAsCustomer(ReservationCompletedEvent event) {
        Member driver = event.reservation().getDriver();
        Member repairShop = event.reservation().getRepairShop();

        if (customerRepository.existsByRepairShopIdAndDriverId(repairShop.getId(), driver.getId())) {
            return;
        }

        Customer customer = Customer.builder()
                .name(driver.getPhoneNumber())
                .phoneNumber(driver.getPhoneNumber())
                .repairShop(repairShop)
                .driver(driver)
                .build();
        customerRepository.save(customer);
    }

}
