package com.pti.pti_service.dao;

import com.pti.pti_service.model.Notification;
import com.pti.pti_service.model.NotificationType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    long countByRecipientIdAndReadFalse(Long recipientId);
    boolean existsByOrderIdAndRecipientIdAndTypeAndReadFalse(
            Long orderId,
            Long recipientId,
            NotificationType type
    );
}