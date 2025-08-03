package com.workerplatform1.repository;

import com.workerplatform1.model.WorkerService;
import com.workerplatform1.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceRepository extends JpaRepository<WorkerService, Long> {

    // Find services by worker (User entity)
    List<WorkerService> findByWorker(User worker);

    // Corrected method to search services by worker's username (case-insensitive)
    List<WorkerService> findByWorker_UsernameIgnoreCase(String workerUsername);

    // Search services by name (case-insensitive)
    List<WorkerService> findByServiceNameContainingIgnoreCase(String serviceName);

    // Find services by both worker's username and service name (case-insensitive)
    List<WorkerService> findByWorker_UsernameAndServiceNameContainingIgnoreCase(String workerUsername, String serviceName);

    // Check if a service already exists for a specific worker by service name
    boolean existsByServiceNameAndWorker(String serviceName, User worker);
}
