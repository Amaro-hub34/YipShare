package com.startupidea.yipshare.database.repository;

import com.startupidea.yipshare.dto.notification.Notification;
import java.util.List;

public interface NotificationRepository {

    List<Notification> getAllNotifications();

    void markAsRead(String id);

    void deleteNotification(String id);
}
