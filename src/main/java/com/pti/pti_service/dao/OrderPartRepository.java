package com.pti.pti_service.dao;

import com.pti.pti_service.model.OrderPart;
import com.pti.pti_service.model.OrderStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderPartRepository extends JpaRepository<OrderPart, Long> {
    List<OrderPart> findByOrderId(Long orderId);
    Optional<OrderPart> findByOrderIdAndPartId(Long orderId, Long partId);

    @Query("""
           SELECT p.sku, p.name, SUM(op.quantity), SUM(op.unitPriceAtUse * op.quantity)
           FROM OrderPart op
           JOIN op.part p
           JOIN op.order o
           WHERE o.createdAt >= :from
             AND o.createdAt < :toExclusive
             AND o.status IN :statuses
           GROUP BY p.sku, p.name
           ORDER BY p.name ASC
           """)
    List<Object[]> summarizeUsedParts(
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive,
            @Param("statuses") Collection<OrderStatus> statuses
    );
}