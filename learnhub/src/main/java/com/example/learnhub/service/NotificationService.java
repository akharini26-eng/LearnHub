
package com.example.learnhub.service;

import com.example.learnhub.entity.Notification;
import com.example.learnhub.entity.User;
import com.example.learnhub.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Send notification to a user
    public void sendNotification(User user, String message) {

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setMessage(message);

        notificationRepository.save(notification);
    }

    // Get all notifications for a user
    public List<Notification> getUserNotifications(User user) {

        return notificationRepository
                .findByUserOrderByCreatedAtDesc(user);
    }

    // Count unread notifications
    public long getUnreadCount(User user) {

        return notificationRepository
                .countByUserAndIsReadFalse(user);
    }

    // Mark notification as read
    public void markAsRead(Long notificationId) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notification.setRead(true);

        notificationRepository.save(notification);
    }
}
