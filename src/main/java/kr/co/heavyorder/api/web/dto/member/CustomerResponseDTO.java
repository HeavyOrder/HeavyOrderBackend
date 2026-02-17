package kr.co.heavyorder.api.web.dto.member;

import kr.co.heavyorder.api.domain.member.Customer;

public record CustomerResponseDTO(Long id, String name, String phoneNumber) {
}
