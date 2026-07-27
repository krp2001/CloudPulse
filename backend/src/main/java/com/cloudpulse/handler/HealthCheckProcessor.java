package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.repository.AlertRepository;
import com.cloudpulse.repository.MonitoredServiceRepository;
import com.cloudpulse.repository.StatusEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Assembles the Chain of Responsibility once and exposes a single entry point for
 * processing a {@link HealthCheckResult}.
 *
 * <p>Wiring order: validate &rarr; availability &rarr; latency &rarr; status change
 * &rarr; alert. Registered as a Spring {@code @Service} so it can be injected wherever
 * a health check is run (e.g. {@code RunHealthCheckCommand}).</p>
 */
@Service
public class HealthCheckProcessor {

    private final ResultHandler chainHead;

    public HealthCheckProcessor(StatusEventRepository statusEventRepository,
                                MonitoredServiceRepository monitoredServiceRepository,
                                AlertRepository alertRepository) {
        ResultHandler validation = new ResponseValidationHandler();
        validation.setNext(new AvailabilityHandler())
                  .setNext(new LatencyHandler())
                  .setNext(new StatusChangeHandler(statusEventRepository, monitoredServiceRepository))
                  .setNext(new AlertCreationHandler(alertRepository));
        this.chainHead = validation;
    }

    /**
     * Push a freshly produced health-check result through the processing chain.
     *
     * <p>Runs in a single transaction so the chain's writes (status event, updated
     * service status, and alert changes) commit all-or-nothing. This matters because
     * {@link StatusChangeHandler} suppresses duplicate events once a change is recorded —
     * without one transaction, a failure after the status update but before the alert
     * write would leave the service marked changed but with no alert, and it would never
     * be retried.</p>
     */
    @Transactional
    public void process(HealthCheckResult result) {
        chainHead.handle(result);
    }
}
