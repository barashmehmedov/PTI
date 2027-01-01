package com.pti.pti_service.dao;

import com.pti.pti_service.model.Quote;
import com.pti.pti_service.model.QuoteStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuoteRepository extends JpaRepository<Quote, Long> {
    List<Quote> findByOrderIdOrderByCreatedAtDesc(Long orderId);
    Optional<Quote> findFirstByOrderIdOrderByCreatedAtDesc(Long orderId);
    boolean existsByOrderIdAndStatus(Long orderId, QuoteStatus status);

    @Query("""
           SELECT q FROM Quote q
           JOIN FETCH q.order o
           JOIN FETCH o.device d
           WHERE q.status = :status
             AND q.createdAt >= :from
             AND q.createdAt < :toExclusive
           ORDER BY q.createdAt DESC
           """)
    List<Quote> findByStatusInPeriod(
            @Param("status") QuoteStatus status,
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive
    );
}