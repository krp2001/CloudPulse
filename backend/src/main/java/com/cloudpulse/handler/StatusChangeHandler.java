package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.ServiceStatus;
import com.cloudpulse.model.StatusEvent;
import com.cloudpulse.repository.MonitoredServiceRepository;
import com.cloudpulse.repository.StatusEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stage 4 — detect and record a status transition.
 *
 * <p>If the freshly evaluated status equals the service's current status, nothing
 * changed, so the chain stops here (no event, no alert — this is what prevents a
 * duplicate alert on every poll). If it changed, a {@link StatusEvent} is persisted,
 * the service's current status is updated, and the result is forwarded so the alert
 * stage can react.</p>
 *
 * <p><b>Integration point (State pattern):</b> recording the transition is where
 * Ashwin's {@code ServiceState} lifecycle (Unknown / Healthy / Degraded / Down /
 * Recovered) will eventually decide the <i>next</i> state — e.g. a DOWN&rarr;HEALTHY
 * transition becoming RECOVERED. For now we record the raw transition faithfully.</p>
 */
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

        // No transition -> nothing to record or alert on; stop the chain here.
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
