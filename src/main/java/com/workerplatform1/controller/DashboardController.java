package com.workerplatform1.controller;

import com.workerplatform1.model.Booking;
import com.workerplatform1.model.Notification;
import com.workerplatform1.model.User;
import com.workerplatform1.model.WorkerService;
import com.workerplatform1.service.BookingService;
import com.workerplatform1.service.NotificationService;
import com.workerplatform1.service.ServiceService;
import com.workerplatform1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private ServiceService serviceService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping("/worker-dashboard")
    public String workerDashboard(@AuthenticationPrincipal UserDetails user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }

        String workerUsername = user.getUsername();
        List<Booking> bookings = bookingService.getBookingsByWorkerUsername(workerUsername);

        System.out.println("Worker: " + workerUsername + " has " + bookings.size() + " bookings");

        model.addAttribute("bookings", bookings);
        model.addAttribute("username", workerUsername);

        return "worker-dashboard";
    }

    @GetMapping("/dashboard")
    public String customerDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        if (userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_WORKER"))) {
            return "redirect:/worker-dashboard";
        }
        if (userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin-dashboard";
        }

        User currentUser = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in database."));

        List<Notification> unreadNotifications = notificationService.getUnreadNotificationsForUser(currentUser);

        // --- PLEASE ADD THIS LINE AGAIN FOR DEBUGGING ---
        System.out.println("DEBUG: Customer '" + currentUser.getUsername() + "' has " + unreadNotifications.size() + " unread notifications.");
        // --- END DEBUG LINE ---

        model.addAttribute("unreadNotifications", unreadNotifications);

        List<Booking> customerBookings = bookingService.getBookingsByCustomer(currentUser.getUsername());
        model.addAttribute("customerBookings", customerBookings);

        model.addAttribute("username", currentUser.getUsername());

        return "dashboard";
    }

    @GetMapping("/my-bookings")
    public String myBookings(@AuthenticationPrincipal UserDetails user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }

        String customerUsername = user.getUsername();
        List<Booking> myBookings = bookingService.getBookingsByCustomer(customerUsername);
        double totalPrice = bookingService.getTotalBookingPrice(customerUsername);

        model.addAttribute("myBookings", myBookings);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("username", customerUsername);

        return "my-bookings";
    }

    @PostMapping("/my-bookings/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found."));

        Booking booking = bookingService.getBookingById(id);

        if (booking != null && booking.getCustomer().getId().equals(currentUser.getId())) {
            bookingService.cancelBooking(id);
        } else {
            System.out.println("⚠️ User " + currentUser.getUsername() + " attempted to cancel booking " + id + " which does not belong to them.");
        }

        return "redirect:/my-bookings";
    }

    @PostMapping("/dashboard/bookings/accept/{id}")
    public String acceptBooking(@PathVariable Long id) {
        bookingService.updateBookingStatus(id, "Accepted");
        return "redirect:/worker-dashboard";
    }

    @PostMapping("/dashboard/bookings/reject/{id}")
    public String rejectBooking(@PathVariable Long id) {
        bookingService.updateBookingStatus(id, "Rejected");
        return "redirect:/worker-dashboard";
    }

    @PostMapping("/dashboard/notifications/markAsRead/{notificationId}")
    public String markNotificationAsRead(@PathVariable Long notificationId, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            User currentUser = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found."));

            Notification notification = notificationService.getNotificationById(notificationId);

            if (notification != null && notification.getUser().getId().equals(currentUser.getId())) {
                notificationService.markNotificationAsRead(notificationId);
            } else {
                System.out.println("❌ User " + currentUser.getUsername() + " attempted to mark notification " + notificationId + " which does not belong to them.");
            }
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/dashboard/notifications/markAllAsRead")
    public String markAllNotificationsAsRead(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            User currentUser = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found."));
            notificationService.markAllNotificationsAsReadForUser(currentUser);
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/api/worker/services")
    @ResponseBody
    public List<WorkerService> getWorkerServices(@AuthenticationPrincipal UserDetails user) {
        return serviceService.getServicesByWorkerUsername(user.getUsername());
    }

    @DeleteMapping("/api/worker/services/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteService(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        if (serviceService.isServiceOwnedByWorker(id, user.getUsername())) {
            serviceService.deleteService(id);
            return ResponseEntity.ok().body(new SuccessResponse("Service deleted successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("You cannot delete this service"));
        }
    }

    static class SuccessResponse {
        public String message;
        public SuccessResponse(String message) { this.message = message; }
    }
    static class ErrorResponse {
        public String message;
        public ErrorResponse(String message) { this.message = message; }
    }
}