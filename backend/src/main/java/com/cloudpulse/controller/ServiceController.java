package com.cloudpulse.controller;

import com.cloudpulse.command.DisableMonitoringCommand;
import com.cloudpulse.command.EnableMonitoringCommand;
import com.cloudpulse.command.RunHealthCheckCommand;
import com.cloudpulse.handler.HealthCheckProcessor;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.monitor.HttpMonitorCreator;
import com.cloudpulse.monitor.MockMonitorCreator;
import com.cloudpulse.monitor.ServiceMonitor;
import com.cloudpulse.repository.HealthCheckResultRepository;
import com.cloudpulse.repository.MonitoredServiceRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final MonitoredServiceRepository serviceRepository;
    private final HealthCheckResultRepository resultRepository;
    private final HealthCheckProcessor processor;
    private final HttpMonitorCreator httpMonitorCreator;
    private final MockMonitorCreator mockMonitorCreator;

    public ServiceController(MonitoredServiceRepository serviceRepository,
                             HealthCheckResultRepository resultRepository,
                             HealthCheckProcessor processor,
                             HttpMonitorCreator httpMonitorCreator,
                             MockMonitorCreator mockMonitorCreator) {
        this.serviceRepository = serviceRepository;
        this.resultRepository = resultRepository;
        this.processor = processor;
        this.httpMonitorCreator = httpMonitorCreator;
        this.mockMonitorCreator = mockMonitorCreator;
    }

    @GetMapping
    public List<MonitoredService> listServices() {
        return serviceRepository.findAll();
    }

    @GetMapping("/{id}")
    public MonitoredService getService(@PathVariable UUID id) {
        return findServiceOrThrow(id);
    }

    @PostMapping
    public MonitoredService registerService(@Valid @RequestBody RegisterServiceRequest request) {
        MonitoredService service =
                new MonitoredService(request.name(), request.healthUrl(), request.monitorType());
        return serviceRepository.save(service);
    }

    /** Runs an immediate manual health check via {@link RunHealthCheckCommand} and returns the updated service. */
    @PostMapping("/{id}/check")
    public MonitoredService runCheck(@PathVariable UUID id) {
        MonitoredService service = findServiceOrThrow(id);
        ServiceMonitor monitor = resolveMonitor(service);
        new RunHealthCheckCommand(service, monitor, processor, resultRepository, serviceRepository).execute();
        return service;
    }

    @PostMapping("/{id}/enable")
    public MonitoredService enable(@PathVariable UUID id) {
        new EnableMonitoringCommand(id, serviceRepository).execute();
        return findServiceOrThrow(id);
    }

    @PostMapping("/{id}/disable")
    public MonitoredService disable(@PathVariable UUID id) {
        new DisableMonitoringCommand(id, serviceRepository).execute();
        return findServiceOrThrow(id);
    }

    private MonitoredService findServiceOrThrow(UUID id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Service not found: " + id));
    }

    /** Factory Method — pick the {@link ServiceMonitor} that matches this service's monitor type. */
    private ServiceMonitor resolveMonitor(MonitoredService service) {
        return switch (service.getMonitorType()) {
            case HTTP -> httpMonitorCreator.createMonitor();
            case MOCK -> mockMonitorCreator.createMonitor();
        };
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoSuchElementException e) {
        return e.getMessage();
    }
}
