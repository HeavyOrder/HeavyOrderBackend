package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.exception.DuplicateEmailException;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.web.dto.*;
import kr.co.heavyorder.api.web.dto.member.MachineDriverDTO;
import kr.co.heavyorder.api.web.dto.member.MemberDTO;
import kr.co.heavyorder.api.web.dto.member.RepairShopDTO;
import kr.co.heavyorder.api.web.dto.member.SupplierCompanyDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {
    private final MemberRepository memberRepository;

    public Member signUpMachineDriver(MachineDriverDTO driver) {
        checkExistEmail(driver);
        Member member = new Member(driver.getEmail(), driver.getPassword(), RoleType.DRIVER, driver.getPhoneNumber(), null, null, null);
        return memberRepository.save(member);
    }

    public Member signUpRepairShop(RepairShopDTO repairShop) {
        checkExistEmail(repairShop);
        Member member = new Member(repairShop.getEmail(), repairShop.getPassword(), RoleType.REPAIR_SHOP, repairShop.getPhoneNumber(), repairShop.getBusinessName(), repairShop.getBusinessNumber(), repairShop.getAddress());
        return memberRepository.save(member);
    }

    public Member signUpSupplierCompany(SupplierCompanyDTO supplierCompany) {
        checkExistEmail(supplierCompany);
        Member member = new Member(supplierCompany.getEmail(), supplierCompany.getPassword(), RoleType.SUPPLIER, supplierCompany.getPhoneNumber(), supplierCompany.getBusinessName(), supplierCompany.getBusinessNumber(), supplierCompany.getAddress());
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Member login(LoginDTO loginDTO) {
        Member member = memberRepository.findByEmail(loginDTO.getEmail()).orElse(null);
        // email 검증
        if (member == null || !loginDTO.getPassword().equals(member.getPassword())) {
            throw new UnauthorizedException("이메일이나 비밀번호가 올바르지 않습니다.");
        }
        return member;
    }

    public Member findMemberById(Long id) {
        return memberRepository.findById(id).orElseThrow(() -> new ResourceNotFound("존재하지 않는 회원입니다."));
    }

    private void checkExistEmail(MemberDTO dto) {
        if (memberRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateEmailException("이미 존재하는 이메일입니다.");
        }
    }
}