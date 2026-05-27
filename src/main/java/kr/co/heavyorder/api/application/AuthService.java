package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.PushTokenRepository;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.exception.DuplicateEmailException;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.infra.repository.ExcavatorModelRepository;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.web.dto.*;
import kr.co.heavyorder.api.web.dto.member.MachineDriverDTO;
import kr.co.heavyorder.api.web.dto.member.MemberDTO;
import kr.co.heavyorder.api.web.dto.member.RepairShopDTO;
import kr.co.heavyorder.api.web.dto.member.SupplierCompanyDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    private final MemberRepository memberRepository;
    private final ExcavatorModelRepository excavatorModelRepository;
    private final PushTokenRepository pushTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public Member signUpMachineDriver(MachineDriverDTO driver) {
        checkExistEmail(driver);
        ExcavatorModel model = excavatorModelRepository.findById(driver.getExcavatorModelId())
                .orElseThrow(() -> new ResourceNotFound("존재하지 않는 굴착기 기종입니다."));
        Member member = Member.builder()
                .email(driver.getEmail())
                .password(passwordEncoder.encode(driver.getPassword()))
                .role(RoleType.DRIVER)
                .phoneNumber(driver.getPhoneNumber())
                .latitude(driver.getLatitude())
                .longitude(driver.getLongitude())
                .build();
        member.updateExcavatorModel(model);
        return memberRepository.save(member);
    }

    public Member signUpRepairShop(RepairShopDTO repairShop) {
        checkExistEmail(repairShop);
        Member member = Member.builder()
                .email(repairShop.getEmail())
                .password(passwordEncoder.encode(repairShop.getPassword()))
                .role(RoleType.REPAIR_SHOP)
                .phoneNumber(repairShop.getPhoneNumber())
                .businessName(repairShop.getBusinessName())
                .address(repairShop.getAddress())
                .latitude(repairShop.getLatitude())
                .longitude(repairShop.getLongitude())
                .build();
        return memberRepository.save(member);
    }

    public Member signUpSupplierCompany(SupplierCompanyDTO supplierCompany) {
        checkExistEmail(supplierCompany);
        Member member = Member.builder()
                .email(supplierCompany.getEmail())
                .password(passwordEncoder.encode(supplierCompany.getPassword()))
                .role(RoleType.SUPPLIER)
                .phoneNumber(supplierCompany.getPhoneNumber())
                .businessName(supplierCompany.getBusinessName())
                .address(supplierCompany.getAddress())
                .build();
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Member login(LoginDTO loginDTO) {
        Member member = memberRepository.findByEmail(loginDTO.getEmail()).orElse(null);
        // email 검증
        if (member == null || !passwordEncoder.matches(loginDTO.getPassword(), member.getPassword())) {
            throw new UnauthorizedException("이메일이나 비밀번호가 올바르지 않습니다.");
        }
        if (member.isDeleted()) {
            throw new UnauthorizedException("탈퇴한 회원입니다.");
        }
        return member;
    }

    public void deleteAccount(Member member) {
        Member target = memberRepository.findById(member.getId())
                .orElseThrow(() -> new ResourceNotFound("회원 정보가 없습니다."));
        pushTokenRepository.deleteAllByMemberId(target.getId());
        target.withdraw();
    }

    private void checkExistEmail(MemberDTO dto) {
        if (memberRepository.existsByEmailAndDeletedFalse(dto.getEmail())) {
            throw new DuplicateEmailException("이미 존재하는 이메일입니다.");
        }
    }
}