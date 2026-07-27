package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.ServiceStatus;
import com.cloudpulse.model.StatusEvent;
import com.cloudpulse.repository.MonitoredServiceRepository;
import com.cloudpulse.repository.StatusEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Step 4: check if the status actually changed since the last check.
// If it did not change, stop here (this stops the same alert being raised on
// every check). If it changed, save a StatusEvent and update the service.
// NOTE: deciding the "next" state (like DOWN -> HEALTHY becoming RECOVERED)
// will later be handled by Ashwin's State pattern. For now we just record it.
public class StatusChangeHandler extends ResultHandler {

    private static final Logger log = LoggerFactory.getLogger(StatusChangeHandler.class);

    private final StatusEventRepository statusEventRepository;
    private final MonitoredServiceRepository monitoredServiceRepository;

    public StatusChangeHandler(StatusEventRepository statusEventRepository,
                               MonitoredServiceRepository monitoredServiceRepository) {
        this.statusEventRepository = statusEventRepository;
        this.monitoredServiceRepository = monitoredServiceRepository;
    }

    @Override
    public void handle(HealthCheckResult result) {
        MonitoredService service = result.getService();
        ServiceStatus previous = service.getCurrentStatus();
        ServiceStatus current = result.getEvaluatedStatus();

        // No change -> nothing to record or alert on.
        if (current == null || current == previous) {
            return;
        }

        String reason = "Status changed from " + previous + " to " + current
                + " (response " + result.getResponseTimeMs() + "ms, http " + result.getHttpStatus() + ")";
        statusEventRepository.save(new StatusEvent(service, previous, current, reason));

        service.setCurrentStatus(current);
        monitoredServiceRepository.save(service);

        log.info("Service '{}' status changed {} -> {}", service.getName(), previous, current);

        passToNext(result);
    }
}
