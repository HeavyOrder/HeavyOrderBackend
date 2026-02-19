package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.CustomerService;
import kr.co.heavyorder.api.domain.member.Customer;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.member.CustomerDTO;
import kr.co.heavyorder.api.web.dto.member.CustomerResponseDTO;
import kr.co.heavyorder.api.web.dto.member.CustomerUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @PostMapping("/customer")
    public ApiResponse<Long> addCustomer(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member repairShop, @Valid @RequestBody CustomerDTO customer) {
        Long id = customerService.registerMyCustomer(repairShop.getId(), customer);
        return ApiResponse.success("고객 등록 완료", id);
    }

    @GetMapping("/customer")
    public ApiResponse<List<CustomerResponseDTO>> getMyCustomerList(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member repairShop) {
        List<CustomerResponseDTO> list = customerService.getAllMyCustomer(repairShop.getId()).stream()
                .map(customer -> new CustomerResponseDTO(customer.getId(), customer.getName(), customer.getPhoneNumber()))
                .toList();
        return ApiResponse.success(list);
    }

    @GetMapping("/customer/{id}")
    public ApiResponse<CustomerResponseDTO> getMyCustomer(@SessionAttribute(SessionConst.LOGIN_MEMBER) Member repairShop, @PathVariable Long id) {
        Customer customer = customerService.findCustomer(repairShop, id);
        return ApiResponse.success(new CustomerResponseDTO(customer.getId(), customer.getName(), customer.getPhoneNumber()));
    }

    @PutMapping("/customer/{id}")
    public ApiResponse<Void> editMyCustomer(@PathVariable Long id, @RequestBody CustomerUpdateDTO customerDTO) {
        customerService.updateMyCustomer(id, customerDTO);
        return ApiResponse.success("업데이트 성공", null);
    }

}
