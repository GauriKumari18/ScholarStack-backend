package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Response.NotificationResponse;
import com.gaurikumari.marketplace.dto.Response.PageResponse;
import com.gaurikumari.marketplace.enums.NotificationType;
import com.gaurikumari.marketplace.exception.NotificationNotFoundException;
import com.gaurikumari.marketplace.mapper.NotificationMapper;
import com.gaurikumari.marketplace.model.Notification;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.NotificationRepository;
import com.gaurikumari.marketplace.security.AuthorizationUtil;
import com.gaurikumari.marketplace.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final int MAX_PAGE_SIZE = 50;

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final AuthorizationUtil authorizationUtil;

    @Override
    @Transactional
    public void createNotification(User recipient, NotificationType type, String title, String message) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setIsRead(false);
        notificationRepository.save(notification);
    }

    // Only ever the logged-in user's notifications. The sort order is fixed (newest first),
    // so there is no client-controlled sort to abuse.
    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE));

        return PageResponse.from(
                notificationRepository
                        .findByRecipientIdOrderByCreatedAtDesc(authorizationUtil.getCurrentUserId(), pageRequest)
                        .map(notificationMapper::toResponse));
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Long currentUserId = authorizationUtil.getCurrentUserId();

        // Someone else's notification looks exactly like a missing one
        Notification notification = notificationRepository.findById(notificationId)
                .filter(n -> n.getRecipient().getId().equals(currentUserId))
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));

        notification.setIsRead(true);
        return notificationMapper.toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public int markAllAsRead() {
        return notificationRepository.markAllAsRead(authorizationUtil.getCurrentUserId());
    }

}