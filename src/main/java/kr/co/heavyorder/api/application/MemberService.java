package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.web.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {
    private final MemberRepository memberRepository;

    public Member signUpMachineDriver(MachineDriverDTO driver) {
        if (checkExistEmail(driver)) {
            return null;
        }
        Member member = new Member(driver.getEmail(), driver.getPassword(), RoleType.DRIVER, driver.getPhoneNumber(), null, null, null);
        return memberRepository.save(member);
    }

    public Member signUpRepairShop(RepairShopDTO repairShop) {
        if (checkExistEmail(repairShop)) {
            return null;
        }
        Member member = new Member(repairShop.getEmail(), repairShop.getPassword(), RoleType.REPAIR_SHOP, repairShop.getPhoneNumber(), repairShop.getBusinessName(), repairShop.getBusinessNumber(), repairShop.getAddress());
        return memberRepository.save(member);
    }

    public Member signUpSupplierCompany(SupplierCompanyDTO supplierCompany) {
        if (checkExistEmail(supplierCompany)) {
            return null;
        }
        Member member = new Member(supplierCompany.getEmail(), supplierCompany.getPassword(), RoleType.SUPPLIER, supplierCompany.getPhoneNumber(), supplierCompany.getBusinessName(), supplierCompany.getBusinessNumber(), supplierCompany.getAddress());
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Member login(LoginDTO loginDTO) {
        Member member = memberRepository.findByEmail(loginDTO.getEmail()).orElse(null);
        // email 검증
        if (member == null) {
            return null;
        }
        // password 검증
        if (loginDTO.getPassword().equals(member.getPassword())) {
            return member;
        }
        return null;
    }

    private boolean checkExistEmail(MemberDTO dto) {
        return memberRepository.existsByEmail(dto.getEmail());
    }
}
