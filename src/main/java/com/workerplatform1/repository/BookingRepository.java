package com.workerplatform1.repository;

import com.workerplatform1.model.Booking;
import com.workerplatform1.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // ✅ Find all bookings for a specific worker
    List<Booking> findByWorkerUsername(String workerUsername);

    // ✅ Find all bookings for a specific customer
    List<Booking> findByCustomerUsername(String customerUsername);

    // ✅ Find unread (notified = true) bookings for a customer
    List<Booking> findByCustomerUsernameAndCustomerNotified(String customerUsername, boolean customerNotified);

    // ✅ Find bookings by status
    List<Booking> findByStatus(BookingStatus status);

    // ✅ Find bookings by worker and status
    List<Booking> findByWorkerUsernameAndStatus(String workerUsername, BookingStatus status);

    // ✅ Find bookings between two dates (used for reports or filtering)
    List<Booking> findByBookingDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    // ✅ Find bookings by customer and status (used in filtering user history)
    List<Booking> findByCustomerUsernameAndStatus(String customerUsername, BookingStatus status);
}
