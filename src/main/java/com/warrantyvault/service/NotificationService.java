package com.warrantyvault.service;

import java.util.List;

import com.warrantyvault.dto.NotificationResponse;

public interface NotificationService {

    List<NotificationResponse> getAllNotifications(Long userId);

    List<NotificationResponse> getUnreadNotifications(Long userId);

    long getUnreadCount(Long userId);

    NotificationResponse markAsRead(Long notificationId, Long userId);
}