package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.excavator.ExcavatorBrand;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExcavatorModelRepository extends JpaRepository<ExcavatorModel, Long> {
    List<ExcavatorModel> findByBrand(ExcavatorBrand brand);
}
