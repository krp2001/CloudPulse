package com.cloudpulse.handler;

import com.cloudpulse.model.Alert;
import com.cloudpulse.model.AlertStatus;
import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.ServiceStatus;
import com.cloudpulse.model.Severity;
import com.cloudpulse.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

/**
 * Stage 5 — turn a confirmed status transition into alerting action.
 *
 * <ul>
 *   <li>{@code DOWN} &rarr; raise a {@link Severity#CRITICAL} alert</li>
 *   <li>{@code DEGRADED} &rarr; raise a {@link Severity#WARNING} alert</li>
 *   <li>{@code HEALTHY} / {@code RECOVERED} &rarr; the service is back, so resolve its
 *       still-open alerts</li>
 * </ul>
 *
 * <p>This stage is only reached when {@link StatusChangeHandler} confirmed the status
 * actually changed. To keep the picture accurate, raising a new alert first resolves any
 * previous still-open alert for the service — so a service always has <b>at most one</b>
 * active alert reflecting its current state, even when it flips between DOWN and DEGRADED
 * without fully recovering in between.</p>
 */
public class AlertCreationHandler extends ResultHandler {

    private static final Logger log = LoggerFactory.getLogger(AlertCreationHandler.class);

    private final AlertRepository alertRepository;

    public AlertCreationHandler(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Override
    public void handle(HealthCheckResult result) {
        MonitoredService service = result.getService();
        ServiceStatus status = result.getEvaluatedStatus();

        switch (status) {
            case DOWN -> supersedeWithNewAlert(service, Severity.CRITICAL,
                    service.getName() + " is DOWN");
            case DEGRADED -> supersedeWithNewAlert(service, Severity.WARNING,
                    service.getName() + " is DEGRADED (" + result.getResponseTimeMs() + "ms)");
            case HEALTHY, RECOVERED -> resolveOpenAlerts(service);
            default -> { /* UNKNOWN — no alerting action */ }
        }

        passToNext(result);
    }

    /**
     * Resolve any alert left open from a previous unhealthy state, then raise a fresh
     * alert of the given severity. This keeps a service down to a single active alert
     * that always reflects its current condition.
     */
    private void supersedeWithNewAlert(MonitoredService service, Severity severity, String message) {
        resolveOpenAlerts(service);
        alertRepository.save(new Alert(service, severity, message));
        log.warn("{} alert raised: {}", severity, message);
    }

    /** Resolve every not-yet-resolved alert for a service (on recovery, or before superseding). */
    private void resolveOpenAlerts(MonitoredService service) {
        List<Alert> alerts = alertRepository.findByService_IdOrderByCreatedAtDesc(service.getId());
        int resolved = 0;
        for (Alert alert : alerts) {
            if (alert.getStatus() != AlertStatus.RESOLVED) {
                alert.setStatus(AlertStatus.RESOLVED);
                alert.setResolvedAt(Instant.now());
                alertRepository.save(alert);
                resolved++;
            }
        }
        if (resolved > 0) {
            log.info("Resolved {} open alert(s) for service '{}'", resolved, service.getName());
        }
    }
}
