//package kr.co.heavyorder.api.infra.repository;
//
//import kr.co.heavyorder.api.domain.member.RepairShop;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//
//public interface RepairShopRepository extends JpaRepository<RepairShop, Long> {
//    Optional<RepairShop> findByMemberId(Long memberId);
//    Optional<RepairShop> findByBusinessNumber(String businessNumber);
//    boolean existsByBusinessNumber(String businessNumber);
//}
