package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.work.WorkLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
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

    @Query("SELECT COALESCE(SUM(w.workingHour), 0) FROM WorkLog w " +
           "WHERE w.writer.id = :memberId AND w.excavatorModel.id = :modelId AND w.dateTime > :since")
    BigDecimal sumWorkingHourAfter(@Param("memberId") Long memberId,
                                   @Param("modelId") Long modelId,
                                   @Param("since") LocalDateTime since);

    @Query("SELECT COALESCE(SUM(w.workingHour), 0) FROM WorkLog w " +
           "WHERE w.writer.id = :memberId AND w.excavatorModel.id = :modelId " +
           "AND w.isBreaker = true AND w.dateTime > :since")
    BigDecimal sumBreakerWorkingHourAfter(@Param("memberId") Long memberId,
                                          @Param("modelId") Long modelId,
                                          @Param("since") LocalDateTime since);
}
