package com.workerplatform1.controller;

import com.workerplatform1.model.Booking;
import com.workerplatform1.model.User;
import com.workerplatform1.model.WorkerService;
import com.workerplatform1.repository.UserRepository;
import com.workerplatform1.service.BookingService;
import com.workerplatform1.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/bookings")
public class ServiceBookingController {

    @Autowired
    private ServiceService serviceService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;

    // ✅ Show booking form
    @GetMapping("/book/{serviceId}")
    public String showBookingForm(@PathVariable("serviceId") Long serviceId, Model model, Principal principal) {
        WorkerService service = serviceService.getServiceById(serviceId);
        model.addAttribute("service", service);  // Add the service details to the model
        return "book_service";  // ➤ View name for the booking form
    }

    // ✅ Save booking (updated to fix the ID/name mismatch issue)
    @PostMapping("/save")
    public String saveBooking(@RequestParam("serviceId") Long serviceId, Principal principal) {
        // Get the currently authenticated customer's username
        String customerUsername = principal.getName();

        // Load full User object from DB
        User customer = userRepository.findByUsername(customerUsername)
                .orElseThrow(() -> new RuntimeException("❌ Customer not found"));

        // Get the service and price
        WorkerService service = serviceService.getServiceById(serviceId);
        double price = service.getPrice();

        // Get customer info from authenticated User object
        String customerName = customer.getFirstName() + " " + customer.getLastName();
        String customerPhone = customer.getPhone();
        String customerAddress = customer.getAddress();

        // Save the booking with verified customer ID and info
        bookingService.saveBooking(
                serviceId,
                customer.getId(),        // ✅ Always correct user ID
                customerName,
                customerPhone,
                customerAddress,
                price
        );

        return "redirect:/bookings/my";  // Redirect after booking
    }

    // ✅ Show confirmation page after booking
    @GetMapping("/confirmation")
    public String showConfirmationPage(Model model) {
        List<WorkerService> services = serviceService.getAllServices(); // or just the booked one if needed
        model.addAttribute("services", services);
        return "confirmation"; // This will render confirmation.html from templates/
    }

    // ✅ Customer - view my bookings
    @GetMapping("/my")
    public String viewMyBookings(Model model, Principal principal) {
        String customerUsername = principal.getName();
        List<Booking> bookings = bookingService.getBookingsByCustomer(customerUsername);

        // Check if customer has unread notifications (e.g., status updated)
        List<Booking> unreadBookings = bookingService.getUnreadBookings(customerUsername);
        boolean hasNotifications = !unreadBookings.isEmpty();
        if (hasNotifications) {
            model.addAttribute("notification", "Some of your bookings have been updated.");
            bookingService.markBookingsAsRead(customerUsername);  // Mark notifications as seen
        }

        model.addAttribute("bookings", bookings);
        return "my-bookings";  // View for customer bookings
    }

    // ✅ Worker - view bookings for their services
    @GetMapping("/worker")
    public String viewBookingsForWorker(Model model, Principal principal) {
        String workerUsername = principal.getName();
        List<Booking> bookings = bookingService.getBookingsByWorkerUsername(workerUsername);
        model.addAttribute("bookings", bookings);
        return "worker-dashboard";  // View for worker dashboard
    }

    // ✅ Worker - accept a booking
    @PostMapping("/accept/{id}")
    public String acceptBooking(@PathVariable("id") Long bookingId) {
        bookingService.updateBookingStatus(bookingId, "ACCEPTED");
        return "redirect:/bookings/worker";  // Redirect to worker dashboard
    }

    // ✅ Worker - reject a booking
    @PostMapping("/reject/{id}")
    public String rejectBooking(@PathVariable("id") Long bookingId) {
        bookingService.updateBookingStatus(bookingId, "REJECTED");
        return "redirect:/bookings/worker";  // Redirect to worker dashboard
    }

    // ✅ Customer - cancel a booking
    @PostMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable("id") Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return "redirect:/bookings/my";  // Redirect to customer bookings page after cancellation
    }
}
