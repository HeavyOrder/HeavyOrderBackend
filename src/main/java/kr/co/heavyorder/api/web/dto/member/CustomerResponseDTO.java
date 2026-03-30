package kr.co.heavyorder.api.web.dto.member;

import kr.co.heavyorder.api.domain.member.Customer;

public record CustomerResponseDTO(Long id, String name, String phoneNumber, Long driverId) {

    public static CustomerResponseDTO from(Customer customer) {
        Long driverId = customer.getDriver() != null ? customer.getDriver().getId() : null;
        return new CustomerResponseDTO(customer.getId(), customer.getName(), customer.getPhoneNumber(), driverId);
    }
}
