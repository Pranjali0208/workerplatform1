package com.workerplatform1.controller;

import com.workerplatform1.model.Booking;
import com.workerplatform1.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CustomerNotificationController {

    @Autowired
    private BookingRepository bookingRepository;

    @PostMapping("/customer/notifications/mark-read/{id}")
    public String markNotificationAsRead(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null) {
            booking.setCustomerNotified(true);  // ✅ Mark as read
            bookingRepository.save(booking);
        }
        return "redirect:/customer/dashboard"; // Redirect to customer dashboard
    }
}
