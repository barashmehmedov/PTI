package com.pti.pti_service.dao;

import com.pti.pti_service.model.OrderStatus;
import com.pti.pti_service.model.ServiceOrder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    List<ServiceOrder> findAllByOrderByCreatedAtDesc();
    List<ServiceOrder> findByDeviceClientIdOrderByCreatedAtDesc(Long clientId);
    List<ServiceOrder> findByTechnicianIdOrderByDueDateAsc(Long technicianId);

    @Query("""
           SELECT o FROM ServiceOrder o
           WHERE o.dueDate < :today
             AND o.status NOT IN :closedStatuses
           ORDER BY o.dueDate ASC
           """)
    List<ServiceOrder> findOverdueOrders(
            @Param("today") LocalDate today,
            @Param("closedStatuses") Collection<OrderStatus> closedStatuses
    );

    @Query("""
           SELECT o FROM ServiceOrder o
           JOIN FETCH o.device d
           JOIN FETCH d.category c
           LEFT JOIN FETCH o.technician t
           WHERE o.createdAt >= :from
             AND o.createdAt < :toExclusive
             AND (:status IS NULL OR o.status = :status)
             AND (:categoryId IS NULL OR c.id = :categoryId)
             AND (:technicianId IS NULL OR t.id = :technicianId)
           ORDER BY o.createdAt DESC
           """)
    List<ServiceOrder> findForReport(
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive,
            @Param("status") OrderStatus status,
            @Param("categoryId") Long categoryId,
            @Param("technicianId") Long technicianId
    );

    @Query("""
           SELECT o FROM ServiceOrder o
           JOIN FETCH o.device d
           JOIN FETCH d.category
           LEFT JOIN FETCH o.technician
           WHERE LOWER(d.serialNumber) = LOWER(:serialNumber)
             AND o.createdAt >= :from
             AND o.createdAt < :toExclusive
           ORDER BY o.createdAt DESC
           """)
    List<ServiceOrder> findHistoryBySerialNumber(
            @Param("serialNumber") String serialNumber,
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive
    );

    @Query("""
           SELECT d.serialNumber, COUNT(o.id)
           FROM ServiceOrder o
           JOIN o.device d
           WHERE o.createdAt >= :from
             AND o.createdAt < :toExclusive
           GROUP BY d.serialNumber
           HAVING COUNT(o.id) >= 2
           ORDER BY COUNT(o.id) DESC
           """)
    List<Object[]> findRepeatRepairSerialCounts(
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive
    );

    long countByDeviceId(Long deviceId);
}