package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.maintenance.MaintenanceHistory;
import kr.co.heavyorder.api.domain.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaintenanceHistoryRepository extends JpaRepository<MaintenanceHistory, Long> {

    Optional<MaintenanceHistory> findTopByMemberAndExcavatorModelAndPartCodeOrderByReplacedAtDesc(
            Member member, ExcavatorModel model, String partCode);

    List<MaintenanceHistory> findByMemberOrderByReplacedAtDesc(Member member);
}
