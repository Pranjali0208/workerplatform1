package com.workerplatform1.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private WorkerService service;

    //@ManyToOne
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;


    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @Column(name = "customer_address", nullable = false)
    private String customerAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status;

    @Column(name = "booking_date", nullable = false)
    private LocalDateTime bookingDate;

    @Column(name = "price", nullable = false)
    private double price;

    @Column(name = "total_price", nullable = false)
    private double totalPrice;
    @Column(name = "customer_notified")
    private boolean customerNotified = false;

    @Column(name = "worker_username")
    private String workerUsername;

    @Column(name = "customer_username")
    private String customerUsername;

    @PrePersist
    protected void onCreate() {
        if (this.bookingDate == null) {
            this.bookingDate = LocalDateTime.now();
        }
        if (this.totalPrice == 0.0) {
            this.totalPrice = this.price;
        }
        if (this.status == null) {
            this.status = BookingStatus.PENDING;
        }
    }

    // Constructors
    public Booking() {}

    public Booking(WorkerService service, User customer, String customerName, String customerPhone,
                   String customerAddress, BookingStatus status, LocalDateTime bookingDate,
                   double price, double totalPrice, boolean customerNotified) {
        this.service = service;
        this.customer = customer;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerAddress = customerAddress;
        this.status = status;
        this.bookingDate = bookingDate;
        this.price = price;
        this.totalPrice = totalPrice;
        this.customerNotified = customerNotified;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public WorkerService getService() { return service; }
    public void setService(WorkerService service) { this.service = service; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getWorkerUsername() {
        return workerUsername;
    }

    public void setWorkerUsername(String workerUsername) {
        this.workerUsername = workerUsername;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public void setCustomerUsername(String customerUsername) {
        this.customerUsername = customerUsername;
    }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public boolean isCustomerNotified() {
        return customerNotified;
    }

    public void setCustomerNotified(boolean customerNotified) {
        this.customerNotified = customerNotified;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", service=" + (service != null ? service.getServiceName() : null) +
                ", customer=" + (customer != null ? customer.getUsername() : null) +
                ", status=" + status +
                ", bookingDate=" + bookingDate +
                '}';
    }
}
