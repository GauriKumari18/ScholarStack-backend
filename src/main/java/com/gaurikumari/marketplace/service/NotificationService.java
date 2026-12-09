package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Response.NotificationResponse;
import com.gaurikumari.marketplace.dto.Response.PageResponse;
import com.gaurikumari.marketplace.enums.NotificationType;
import com.gaurikumari.marketplace.model.User;

public interface NotificationService {

    // Called by other services. Runs inside the caller's transaction, so the notification
    // is saved or rolled back together with the business change that caused it.
    void createNotification(User recipient, NotificationType type, String title, String message);

    PageResponse<NotificationResponse> getMyNotifications(int page, int size);

    NotificationResponse markAsRead(Long notificationId);

    int markAllAsRead();

}