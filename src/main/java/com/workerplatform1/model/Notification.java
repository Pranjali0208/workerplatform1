package com.workerplatform1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications") // Table to store notifications
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne // A notification belongs to one user (customer)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // The customer who will receive the notification

    @ManyToOne // Optional: Link notification to a specific booking for context
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(nullable = false)
    private String message; // The actual notification text (e.g., "Your booking for Fan Repair has been Accepted!")

    @Column(nullable = false)
    private String type; // e.g., "BOOKING_STATUS_UPDATE", "GENERAL_INFO", "ALERT"

    @Column(name = "is_read", nullable = false)
    private boolean isRead; // True if the customer has seen/marked it as read

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Constructors
    public Notification() {
        this.isRead = false; // Default to unread
        this.createdAt = LocalDateTime.now(); // Set creation timestamp
    }

    public Notification(User user, Booking booking, String message, String type) {
        this(); // Call default constructor to set isRead and createdAt
        this.user = user;
        this.booking = booking;
        this.message = message;
        this.type = type;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", booking=" + (booking != null ? booking.getId() : "null") +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                '}';
    }
}