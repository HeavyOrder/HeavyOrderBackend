package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.work.WorkLogPhoto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkLogPhotoRepository extends JpaRepository<WorkLogPhoto, Long> {
    @EntityGraph(attributePaths = {"workLog", "workLog.writer"})
    Optional<WorkLogPhoto> findWithWorkLogById(Long id);
}
