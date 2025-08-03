package com.workerplatform1.repository;

import com.workerplatform1.model.Notification;
import com.workerplatform1.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // Find all notifications for a specific user, ordered by creation date (newest first)
    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    // Find all unread notifications for a specific user, ordered by creation date (newest first)
    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);
}