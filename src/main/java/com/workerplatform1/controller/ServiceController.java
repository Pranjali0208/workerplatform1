package com.workerplatform1.controller;

import com.workerplatform1.exception.ResourceNotFoundException;
import com.workerplatform1.model.Booking;
import com.workerplatform1.model.User;
import com.workerplatform1.model.WorkerService;
import com.workerplatform1.service.BookingService;
import com.workerplatform1.service.ImageService;
import com.workerplatform1.service.ServiceService;
import com.workerplatform1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
// 👇 Add this import at the top
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
@RequestMapping("/services")
public class ServiceController {

    @Autowired
    private ServiceService serviceService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ImageService imageService;

    @Autowired
    private BookingService bookingService;

    // Display list of all services
    @GetMapping
    public String listServices(Model model) {
        model.addAttribute("services", serviceService.getAllServices());
        return "services";
    }

    // Display form to add a new service (only for workers)
    @PreAuthorize("hasRole('WORKER')")
    @GetMapping("/add_service")
    public String showAddServiceForm(Model model, Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        model.addAttribute("workerUsername", user.getUsername());
        model.addAttribute("workerId", user.getId());
        return "add_service";
    }

    // Handle adding a new service (only for workers)
    @PreAuthorize("hasRole('WORKER')")
    @PostMapping("/add_service")
    public String addService(@RequestParam("workerId") Long workerId,
                             @RequestParam("serviceName") String serviceName,
                             @RequestParam("price") Double price,
                             @RequestParam(value = "image", required = false) MultipartFile image,
                             Model model) {
        User worker = userRepository.findById(workerId)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found"));

        if (serviceService.serviceExists(serviceName, worker)) {
            model.addAttribute("errorMessage", "You already have a service with this name.");
            return "error";
        }

        String imagePath = (image != null && !image.isEmpty()) ? imageService.saveImage(image) : null;

        WorkerService workerService = new WorkerService();
        workerService.setServiceName(serviceName);
        workerService.setPrice(price);
        workerService.setImagePath(imagePath);
        workerService.setWorker(worker);
        workerService.setWorkerUsername(worker.getUsername());
        workerService.setWorkerContact(worker.getPhone());

        serviceService.saveService(workerService);
        return "redirect:/worker/dashboard";
    }

    // Display service details
    @GetMapping("/{id}")
    public String serviceDetails(@PathVariable Long id, Model model) {
        WorkerService service = serviceService.getServiceById(id);
        model.addAttribute("service", service);
        return "service-details";
    }

    // Update service details (only for workers)
    @PreAuthorize("hasRole('WORKER')")
    @PostMapping("/update/{id}")
    public String updateService(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails user,
                                @ModelAttribute WorkerService updatedService,
                                @RequestParam(value = "image", required = false) MultipartFile image,
                                Model model) {
        WorkerService existingService = serviceService.getServiceById(id);

        if (!existingService.getWorkerUsername().equals(user.getUsername())) {
            model.addAttribute("errorMessage", "Unauthorized action.");
            return "error";
        }

        existingService.setServiceName(updatedService.getServiceName());
        existingService.setPrice(updatedService.getPrice());

        if (image != null && !image.isEmpty()) {
            imageService.deleteImage(existingService.getImagePath());
            String fileName = imageService.saveImage(image);
            existingService.setImagePath(fileName);
        }

        serviceService.saveService(existingService);
        return "redirect:/worker/dashboard";
    }

    // Delete service (only for workers)
    @PreAuthorize("hasRole('WORKER')")
    @PostMapping("/delete/{id}")
    public String deleteService(@PathVariable Long id, @AuthenticationPrincipal UserDetails user, Model model) {
        WorkerService service = serviceService.getServiceById(id);

        if (!service.getWorkerUsername().equals(user.getUsername())) {
            model.addAttribute("errorMessage", "Unauthorized action.");
            return "error";
        }

        if (service.getImagePath() != null) {
            imageService.deleteImage(service.getImagePath());
        }

        serviceService.deleteService(id);
        return "redirect:/worker/dashboard";
    }

    // ✅ GET method to show the booking form
    @GetMapping("/book/{id}")
    public String showBookingForm(@PathVariable Long id, Model model) {
        WorkerService service = serviceService.getServiceById(id);
        if (service == null) {
            model.addAttribute("errorMessage", "Service not found.");
            return "error";
        }
        model.addAttribute("service", service);
        return "book_service"; // Make sure this template exists!
    }

    // ✅ POST method to handle booking submission
    @PostMapping("/book/{id}")
    public String bookService(@PathVariable Long id,
                              @RequestParam String customerPhone,
                              @RequestParam String customerAddress,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {

        WorkerService service = serviceService.getServiceById(id);
        if (service == null) {
            model.addAttribute("errorMessage", "Service not found.");
            return "error";
        }

        Long workerId = service.getWorker().getId();
        String customerUsername = userDetails.getUsername();
        double price = service.getPrice();

        Booking booking = bookingService.saveBooking(id, workerId, customerPhone, customerAddress, customerUsername, price);

        if (booking != null) {
            model.addAttribute("booking", booking);
            return "redirect:/bookings/confirmation"; // Or another confirmation page
        } else {
            model.addAttribute("errorMessage", "Booking failed.");
            return "error";
        }
    }
}
