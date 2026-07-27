package com.cloudpulse.integration;

import com.cloudpulse.command.AcknowledgeAlertCommand;
import com.cloudpulse.command.ResolveAlertCommand;
import com.cloudpulse.command.RunHealthCheckCommand;
import com.cloudpulse.handler.HealthCheckProcessor;
import com.cloudpulse.model.Alert;
import com.cloudpulse.model.AlertStatus;
import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitorType;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.ServiceStatus;
import com.cloudpulse.model.StatusEvent;
import com.cloudpulse.monitor.ServiceMonitor;
import com.cloudpulse.repository.AlertRepository;
import com.cloudpulse.repository.HealthCheckResultRepository;
import com.cloudpulse.repository.MonitoredServiceRepository;
import com.cloudpulse.repository.StatusEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end integration test for Meet's processing &amp; alert workflow.
 *
 * <p>Unlike the fast unit tests, this boots the <b>real</b> Spring context (H2 database,
 * real Spring Data repositories, and the real {@link HealthCheckProcessor} chain) and
 * drives a {@link RunHealthCheckCommand} through a full lifecycle:
 * {@code HEALTHY -> DEGRADED -> DOWN -> RECOVERED}, then acknowledges and resolves an
 * alert. Run it to watch the chain work against an actual database — the handler and
 * command log lines print to the console as each step runs.</p>
 */
@SpringBootTest
class ProcessingWorkflowIntegrationTest {

    @Autowired
    private HealthCheckProcessor processor;
    @Autowired
    private MonitoredServiceRepository serviceRepository;
    @Autowired
    private HealthCheckResultRepository resultRepository;
    @Autowired
    private AlertRepository alertRepository;
    @Autowired
    private StatusEventRepository statusEventRepository;

    /** A monitor whose responses are scripted, so we can simulate a service degrading and recovering. */
    private static class ScriptedMonitor implements ServiceMonitor {
        private final Deque<HealthCheckResult> scripted = new ArrayDeque<>();

        void enqueue(boolean reachable, int httpStatus, long responseTimeMs) {
            scripted.add(new HealthCheckResult(reachable, httpStatus, responseTimeMs, "scripted"));
        }

        @Override
        public HealthCheckResult check(MonitoredService service) {
            return scripted.poll();
        }
    }

    @Test
    void fullLifecycle_thenAcknowledgeAndResolve() {
        // Register a service in the real database (it gets a generated UUID).
        MonitoredService payment = serviceRepository.save(
                new MonitoredService("Payment", "http://localhost:8081/health", MonitorType.MOCK));

        // Script four checks: fast, slow, unreachable, fast-again.
        ScriptedMonitor monitor = new ScriptedMonitor();
        monitor.enqueue(true, 200, 120);    // healthy
        monitor.enqueue(true, 200, 1500);   // slow  -> degraded
        monitor.enqueue(false, 0, 5000);    // gone  -> down
        monitor.enqueue(true, 200, 130);    // back  -> healthy (recovery)

        for (int i = 1; i <= 4; i++) {
            new RunHealthCheckCommand(payment, monitor, processor, resultRepository, serviceRepository)
                    .execute();
            ServiceStatus now = serviceRepository.findById(payment.getId()).orElseThrow().getCurrentStatus();
            System.out.println(">> after check " + i + " -> status = " + now);
        }

        // After the round-trip the service should be healthy again.
        ServiceStatus finalStatus =
                serviceRepository.findById(payment.getId()).orElseThrow().getCurrentStatus();
        assertEquals(ServiceStatus.HEALTHY, finalStatus);

        // Four checks -> four persisted health-check rows.
        assertEquals(4, resultRepository.findByService_IdOrderByCheckedAtDesc(payment.getId()).size());

        // Transitions: UNKNOWN->HEALTHY->DEGRADED->DOWN->HEALTHY = 4 status events.
        List<StatusEvent> events =
                statusEventRepository.findByService_IdOrderByOccurredAtDesc(payment.getId());
        assertEquals(4, events.size());
        System.out.println(">> status events recorded: " + events.size());

        // Alerts: one WARNING (degraded) + one CRITICAL (down); both auto-resolved on recovery.
        List<Alert> alerts = alertRepository.findByService_IdOrderByCreatedAtDesc(payment.getId());
        assertEquals(2, alerts.size());
        assertTrue(alerts.stream().allMatch(a -> a.getStatus() == AlertStatus.RESOLVED));
        System.out.println(">> alerts raised: " + alerts.size() + " (both auto-resolved on recovery)");

        // --- Exercise the alert commands: force a fresh outage so there is an OPEN alert. ---
        monitor.enqueue(false, 0, 5000);
        new RunHealthCheckCommand(payment, monitor, processor, resultRepository, serviceRepository)
                .execute();
        Alert open = alertRepository.findByStatusOrderByCreatedAtDesc(AlertStatus.OPEN).get(0);

        new AcknowledgeAlertCommand(open.getId(), "meet", alertRepository).execute();
        assertEquals(AlertStatus.ACKNOWLEDGED,
                alertRepository.findById(open.getId()).orElseThrow().getStatus());

        new ResolveAlertCommand(open.getId(), alertRepository).execute();
        assertEquals(AlertStatus.RESOLVED,
                alertRepository.findById(open.getId()).orElseThrow().getStatus());

        System.out.println(">> command flow OK: alert acknowledged by 'meet', then resolved");
    }
}
