package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.work.WorkLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

    Page<WorkLog> findByWriterIdAndDateTimeBetween(
            Long writerId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"writer", "photos"})
    Optional<WorkLog> findWithPhotosById(Long id);
}
