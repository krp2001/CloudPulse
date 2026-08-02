package com.cloudpulse.controller;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.repository.HealthCheckResultRepository;
import com.cloudpulse.repository.MonitoredServiceRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/** Read-only API for a service's persisted health-check history. */
@RestController
@RequestMapping("/api/services/{serviceId}/health-checks")
public class HealthCheckHistoryController {

    private final HealthCheckResultRepository resultRepository;
    private final MonitoredServiceRepository serviceRepository;

    public HealthCheckHistoryController(
            HealthCheckResultRepository resultRepository,
            MonitoredServiceRepository serviceRepository) {
        this.resultRepository = resultRepository;
        this.serviceRepository = serviceRepository;
    }

    /** Returns the service's results newest first, including an empty history. */
    @GetMapping
    @Transactional(readOnly = true)
    public List<HealthCheckResultResponse> listForService(@PathVariable UUID serviceId) {
        if (!serviceRepository.existsById(serviceId)) {
            throw new NoSuchElementException("Service not found: " + serviceId);
        }

        List<HealthCheckResult> results =
                resultRepository.findByService_IdOrderByCheckedAtDesc(serviceId);
        return results.stream().map(HealthCheckResultResponse::from).toList();
    }
}
