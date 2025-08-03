package com.workerplatform1.service;

import com.workerplatform1.model.Notification;
import com.workerplatform1.model.User;
import com.workerplatform1.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Notification saveNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    public List<Notification> getUnreadNotificationsForUser(User user) {
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }

    public List<Notification> getAllNotificationsForUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id).orElse(null);
    }

    public void markNotificationAsRead(Long notificationId) {
        Optional<Notification> notificationOptional = notificationRepository.findById(notificationId);
        notificationOptional.ifPresent(notification -> {
            if (!notification.isRead()) { // Only update if not already read
                notification.setRead(true);
                notificationRepository.save(notification);
                System.out.println("✅ Notification ID " + notificationId + " marked as read.");
            }
        });
    }

    public void markAllNotificationsAsReadForUser(User user) {
        List<Notification> unreadNotifications = notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
        if (!unreadNotifications.isEmpty()) {
            unreadNotifications.forEach(notification -> notification.setRead(true));
            notificationRepository.saveAll(unreadNotifications);
            System.out.println("✅ Marked all unread notifications as read for user: " + user.getUsername());
        } else {
            System.out.println("⚠️ No unread notifications to mark as read for user: " + user.getUsername());
        }
    }
}