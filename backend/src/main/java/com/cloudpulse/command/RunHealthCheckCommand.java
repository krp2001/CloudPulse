package com.cloudpulse.command;

import com.cloudpulse.handler.HealthCheckProcessor;
import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.monitor.ServiceMonitor;
import com.cloudpulse.repository.HealthCheckResultRepository;
import com.cloudpulse.repository.MonitoredServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

/**
 * Runs one health check for a single service and processes the outcome:
 * <ol>
 *   <li>ask the {@link ServiceMonitor} to check the service,</li>
 *   <li>push the result through the {@link HealthCheckProcessor} chain
 *       (which records status changes and raises/resolves alerts),</li>
 *   <li>persist the result and stamp the service's {@code lastCheckedAt}.</li>
 * </ol>
 *
 * <p>This command is the bridge between Katha's monitoring engine and this milestone's
 * processing chain, and is what the scheduler / "Run check now" button will invoke.</p>
 */
public class RunHealthCheckCommand implements MonitoringCommand {

    private static final Logger log = LoggerFactory.getLogger(RunHealthCheckCommand.class);

    private final MonitoredService service;
    private final ServiceMonitor monitor;
    private final HealthCheckProcessor processor;
    private final HealthCheckResultRepository resultRepository;
    private final MonitoredServiceRepository serviceRepository;

    public RunHealthCheckCommand(MonitoredService service,
                                 ServiceMonitor monitor,
                                 HealthCheckProcessor processor,
                                 HealthCheckResultRepository resultRepository,
                                 MonitoredServiceRepository serviceRepository) {
        this.service = service;
        this.monitor = monitor;
        this.processor = processor;
        this.resultRepository = resultRepository;
        this.serviceRepository = serviceRepository;
    }

    @Override
    public void execute() {
        HealthCheckResult result = monitor.check(service);
        result.setService(service);

        // Run the result through the processing chain (status change + alerting)...
        processor.process(result);

        // ...then persist the raw result and update when the service was last checked.
        resultRepository.save(result);
        service.setLastCheckedAt(Instant.now());
        serviceRepository.save(service);

        log.debug("Ran health check for '{}': reachable={}, status={}",
                service.getName(), result.isReachable(), result.getEvaluatedStatus());
    }
}
