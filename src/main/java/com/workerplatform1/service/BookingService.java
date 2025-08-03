package com.workerplatform1.service;

import com.workerplatform1.model.Booking;
import com.workerplatform1.model.BookingStatus;
import com.workerplatform1.model.Notification;
import com.workerplatform1.model.User;
import com.workerplatform1.model.WorkerService;
import com.workerplatform1.repository.BookingRepository;
import com.workerplatform1.repository.ServiceRepository;
import com.workerplatform1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceRepository workerServiceRepository;

    @Autowired
    private NotificationService notificationService; // Injected NotificationService

    /**
     * Retrieves a list of bookings associated with a specific worker's username.
     *
     * @param workerUsername The username of the worker.
     * @return A list of Booking objects.
     */
    public List<Booking> getBookingsByWorkerUsername(String workerUsername) {
        return bookingRepository.findByWorkerUsername(workerUsername);
    }

    /**
     * Retrieves a list of unread bookings for a specific customer.
     * Note: With the new Notification system, this method and the `customerNotified` flag
     * might become redundant. Notifications are now managed via the Notification entity.
     *
     * @param customerUsername The username of the customer.
     * @return A list of unread Booking objects.
     */
    public List<Booking> getUnreadBookings(String customerUsername) {
        return bookingRepository.findByCustomerUsernameAndCustomerNotified(customerUsername, true);
    }

    /**
     * Retrieves a booking by its ID.
     *
     * @param bookingId The ID of the booking.
     * @return The Booking object.
     * @throws RuntimeException if the booking is not found.
     */
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("❌ ERROR: Booking not found with ID: " + bookingId));
    }

    /**
     * Retrieves all bookings made by a specific customer.
     *
     * @param customerUsername The username of the customer.
     * @return A list of Booking objects.
     */
    public List<Booking> getBookingsByCustomer(String customerUsername) {
        return bookingRepository.findByCustomerUsername(customerUsername);
    }

    /**
     * Retrieves bookings for a specific customer filtered by status.
     *
     * @param customerUsername The username of the customer.
     * @param status           The status to filter by (e.g., "PENDING", "ACCEPTED", "REJECTED").
     * @return A list of Booking objects matching the criteria.
     * @throws RuntimeException if the provided status is invalid.
     */
    public List<Booking> getBookingsByCustomerAndStatus(String customerUsername, String status) {
        try {
            BookingStatus bookingStatus = BookingStatus.valueOf(status.toUpperCase());
            return bookingRepository.findByCustomerUsernameAndStatus(customerUsername, bookingStatus);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("❌ Invalid status: " + status);
        }
    }

    /**
     * Saves a new booking based on provided details.
     *
     * @param serviceId       The ID of the worker service being booked.
     * @param customerId      The ID of the customer making the booking.
     * @param customerName    The name of the customer.
     * @param customerPhone   The phone number of the customer.
     * @param customerAddress The address of the customer.
     * @param price           The price of the service at the time of booking.
     * @return The saved Booking object.
     * @throws RuntimeException if the service or customer is not found.
     */
    public Booking saveBooking(Long serviceId, Long customerId,
                               String customerName, String customerPhone, String customerAddress, double price) {

        WorkerService service = workerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("❌ Service not found"));

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("❌ Customer not found"));

        Booking booking = new Booking();
        booking.setService(service);
        booking.setCustomer(customer);
        booking.setCustomerName(customerName);
        booking.setCustomerPhone(customerPhone);
        booking.setCustomerAddress(customerAddress);
        booking.setWorkerUsername(service.getWorkerUsername()); // Set worker username from the service
        booking.setCustomerUsername(customer.getUsername()); // Set customer username
        booking.setStatus(BookingStatus.PENDING); // Default status for new bookings
        booking.setPrice(price);
        booking.setTotalPrice(price); // Assuming total price is initially same as price
        booking.setCustomerNotified(false); // Initially false, notifications now handled by Notification entity

        return bookingRepository.save(booking);
    }

    /**
     * Calculates the total price of all bookings for a given customer.
     *
     * @param customerUsername The username of the customer.
     * @return The total sum of prices of all their bookings.
     */
    public double getTotalBookingPrice(String customerUsername) {
        List<Booking> bookings = bookingRepository.findByCustomerUsername(customerUsername);
        return bookings.stream().mapToDouble(Booking::getTotalPrice).sum();
    }

    /**
     * Updates the status of a booking and creates a corresponding notification for the customer.
     *
     * @param bookingId The ID of the booking to update.
     * @param status    The new status for the booking (e.g., "ACCEPTED", "REJECTED").
     * @throws RuntimeException if the booking is not found or the status is invalid.
     */
    public void updateBookingStatus(Long bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("❌ Booking not found"));

        try {
            BookingStatus oldStatus = booking.getStatus();
            BookingStatus newStatus = BookingStatus.valueOf(status.toUpperCase());

            // Only proceed if the status is actually changing to avoid duplicate notifications
            if (oldStatus != newStatus) {
                booking.setStatus(newStatus);
                // The `customerNotified` flag on Booking is now managed by the dedicated Notification entity
                bookingRepository.save(booking);

                // --- CREATE THE NOTIFICATION FOR THE CUSTOMER ---
                String notificationMessage = String.format(
                        "Your booking for '%s' (ID: %d) has been %s.",
                        booking.getService().getServiceName(), // Get service name from the booking
                        booking.getId(),
                        newStatus.toString().toLowerCase() // e.g., "accepted", "rejected"
                );

                // Ensure the customer object is loaded. If it's lazy-loaded,
                // accessing it will trigger a fetch. A fallback is provided.
                User customer = booking.getCustomer();
                if (customer == null) {
                    // Fallback: If for some reason the customer object isn't loaded (e.g., due to specific fetch types)
                    // fetch it using the customerUsername stored in the booking.
                    customer = userRepository.findByUsername(booking.getCustomerUsername())
                            .orElseThrow(() -> new RuntimeException("Customer not found for notification: " + booking.getCustomerUsername()));
                }

                // Debug print to confirm the correct customer ID is being used for the notification
                System.out.println("DEBUG: Creating notification for customer ID: " + customer.getId() + " (Username: " + customer.getUsername() + ")");

                // Create and save the notification, associating it with the actual customer and the booking
                Notification notification = new Notification(
                        customer, // CORRECT: Associate the notification with the customer User object
                        booking,  // Pass the booking object for context
                        notificationMessage,
                        "BOOKING_STATUS_UPDATE" // Type of notification
                );
                notificationService.saveNotification(notification);
                System.out.println("✅ Booking ID " + bookingId + " updated to " + newStatus + ", customer notification created.");
            } else {
                System.out.println("⚠️ Booking ID " + bookingId + " status is already " + newStatus + ". No new notification sent.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Invalid status: " + status + " for Booking ID " + bookingId);
        }
    }

    /**
     * Handles the cancellation of a booking and creates a notification for the customer.
     * The booking status is set to REJECTED upon cancellation.
     *
     * @param bookingId The ID of the booking to cancel.
     * @throws RuntimeException if the booking is not found.
     */
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("❌ ERROR: Booking not found with ID: " + bookingId));

        // Only proceed if status is not already REJECTED (or a similar final state)
        if (booking.getStatus() != BookingStatus.REJECTED) {
            booking.setStatus(BookingStatus.REJECTED); // Set status to REJECTED (or you could use a new CANCELLED enum)
            // The `customerNotified` flag on Booking is now managed by the dedicated Notification entity
            bookingRepository.save(booking);

            // --- CREATE THE NOTIFICATION FOR CANCELLATION ---
            String notificationMessage = String.format(
                    "Your booking for '%s' (ID: %d) has been cancelled/rejected.",
                    booking.getService().getServiceName(),
                    booking.getId()
            );

            // Ensure the customer object is loaded.
            User customer = booking.getCustomer();
            if (customer == null) {
                customer = userRepository.findByUsername(booking.getCustomerUsername())
                        .orElseThrow(() -> new RuntimeException("Customer not found for notification: " + booking.getCustomerUsername()));
            }

            // Debug print to confirm the correct customer ID is being used for the notification
            System.out.println("DEBUG: Creating notification for customer ID: " + customer.getId() + " (Username: " + customer.getUsername() + ")");

            // Create and save the cancellation notification
            Notification notification = new Notification(
                    customer, // CORRECT: Associate the notification with the customer User object
                    booking,
                    notificationMessage,
                    "BOOKING_CANCELLED" // Specific type for cancellation
            );
            notificationService.saveNotification(notification);
            System.out.println("✅ Booking canceled with ID: " + bookingId + ", customer notification created.");
        } else {
            System.out.println("⚠️ Booking ID " + bookingId + " is already cancelled/rejected. No new notification sent.");
        }
    }

    /**
     * Marks the `customerNotified` flag on bookings as false.
     * Note: This method is largely redundant now that a dedicated `Notification` entity
     * and `NotificationService` handle notification read status. It may be removed
     * if no other parts of the application explicitly rely on this flag for "unread" logic.
     *
     * @param customerUsername The username of the customer.
     */
    public void markBookingsAsRead(String customerUsername) {
        List<Booking> unreadBookings = bookingRepository.findByCustomerUsernameAndCustomerNotified(customerUsername, true);
        if (!unreadBookings.isEmpty()) {
            unreadBookings.forEach(booking -> booking.setCustomerNotified(false));
            bookingRepository.saveAll(unreadBookings);
            System.out.println("✅ Marked all unread bookings as read for customer: " + customerUsername);
        } else {
            System.out.println("⚠️ No unread bookings found for: " + customerUsername);
        }
    }
}