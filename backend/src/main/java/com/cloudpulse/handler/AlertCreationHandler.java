package com.cloudpulse.handler;

import com.cloudpulse.model.Alert;
import com.cloudpulse.model.AlertStatus;
import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.ServiceStatus;
import com.cloudpulse.model.Severity;
import com.cloudpulse.repository.AlertRepository;
import com.cloudpulse.repository.MaintenanceWindowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

// Step 5: turn a status change into an alert action.
//   DOWN     -> raise a CRITICAL alert
//   DEGRADED -> raise a WARNING alert
//   HEALTHY  -> service is back, so resolve its open alerts
// Before raising a new alert we resolve the old one, so a service only ever
// keeps one open alert that matches its current state.
public class AlertCreationHandler extends ResultHandler {

    private static final Logger log = LoggerFactory.getLogger(AlertCreationHandler.class);

    private final AlertRepository alertRepository;
    private final MaintenanceWindowRepository maintenanceWindowRepository;

    public AlertCreationHandler(AlertRepository alertRepository,
                                 MaintenanceWindowRepository maintenanceWindowRepository) {
        this.alertRepository = alertRepository;
        this.maintenanceWindowRepository = maintenanceWindowRepository;
    }

    @Override
    public void handle(HealthCheckResult result) {
        MonitoredService service = result.getService();
        ServiceStatus status = result.getEvaluatedStatus();

        if (isUnderMaintenance(service)) {
            log.debug("Suppressing alert evaluation for '{}': maintenance window active", service.getName());
            passToNext(result);
            return;
        }

        switch (status) {
            case DOWN -> supersedeWithNewAlert(service, Severity.CRITICAL,
                    service.getName() + " is DOWN");
            case DEGRADED -> supersedeWithNewAlert(service, Severity.WARNING,
                    service.getName() + " is DEGRADED (" + result.getResponseTimeMs() + "ms)");
            case HEALTHY, RECOVERED -> resolveOpenAlerts(service);
            default -> { /* UNKNOWN - no alert */ }
        }

        passToNext(result);
    }

    private boolean isUnderMaintenance(MonitoredService service) {
        Instant now = Instant.now();
        return maintenanceWindowRepository
                .existsByService_IdAndStartsAtLessThanEqualAndEndsAtGreaterThan(service.getId(), now, now);
    }

    // Resolve any old open alert first, then raise a new one of the given severity.
    private void supersedeWithNewAlert(MonitoredService service, Severity severity, String message) {
        resolveOpenAlerts(service);
        alertRepository.save(new Alert(service, severity, message));
        log.warn("{} alert raised: {}", severity, message);
    }

    // Mark all not-yet-resolved alerts for this service as RESOLVED.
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
