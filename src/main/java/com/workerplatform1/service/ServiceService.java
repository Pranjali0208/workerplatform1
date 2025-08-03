package com.workerplatform1.service;

import com.workerplatform1.model.WorkerService;
import com.workerplatform1.model.User;
import com.workerplatform1.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceService {

    @Autowired
    private ServiceRepository serviceRepository;

    // Get all services
    public List<WorkerService> getAllServices() {
        return serviceRepository.findAll();
    }

    // Save a new service
    public WorkerService saveService(WorkerService workerService) {
        if (workerService.getWorker() == null) {
            throw new RuntimeException("Worker must be set before saving a service!");
        }
        return serviceRepository.save(workerService);
    }

    // Get a service by its ID
    public WorkerService getServiceById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found with ID: " + id));
    }

    // Delete a service by its ID
    public void deleteService(Long id) {
        if (!serviceRepository.existsById(id)) {
            throw new RuntimeException("Service not found with ID: " + id);
        }
        serviceRepository.deleteById(id);
    }

    // Get services by worker's username
    public List<WorkerService> getServicesByWorkerUsername(String workerUsername) {
        return serviceRepository.findByWorker_UsernameIgnoreCase(workerUsername);
    }

    // Check if a service already exists for a worker with the given service name
    public boolean serviceExists(String serviceName, User worker) {
        return serviceRepository.existsByServiceNameAndWorker(serviceName, worker);
    }

    // Check if a service is owned by a worker
    public boolean isServiceOwnedByWorker(Long serviceId, String workerUsername) {
        WorkerService workerService = serviceRepository.findById(serviceId).orElse(null);
        return workerService != null && workerService.getWorkerUsername().equals(workerUsername);
    }
}
