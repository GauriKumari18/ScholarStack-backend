package com.gaurikumari.marketplace.repository;

import com.gaurikumari.marketplace.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("update Notification n set n.isRead = true where n.recipient.id = :userId and n.isRead = false")
    int markAllAsRead(@Param("userId") Long userId);

}