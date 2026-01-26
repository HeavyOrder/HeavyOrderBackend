//package kr.co.heavyorder.api.infra.repository;
//
//import kr.co.heavyorder.api.domain.member.SupplierCompany;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//
//public interface SupplierCompanyRepository extends JpaRepository<SupplierCompany, Long> {
//    Optional<SupplierCompany> findByMemberId(Long memberId);
//    Optional<SupplierCompany> findByBusinessName(String businessName);
//    boolean existsByBusinessNumber(String businessNumber);
//}
