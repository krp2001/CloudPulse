package com.cloudpulse.integration;

import com.cloudpulse.handler.StatusChangeHandler;
import com.cloudpulse.lifecycle.ServiceStateMachine;
import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.MonitorType;
import com.cloudpulse.model.MonitoredService;
import com.cloudpulse.model.ServiceStatus;
import com.cloudpulse.model.StatusEvent;
import com.cloudpulse.observer.StatusEventPublisher;
import com.cloudpulse.repository.MonitoredServiceRepository;
import com.cloudpulse.repository.StatusEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Proves the core M3 behavior: StatusChangeHandler notifies the Observer only AFTER the
// transaction commits, and not at all if it rolls back. Uses a fresh publisher with a
// capturing subscriber so it doesn't touch the shared publisher bean.
@SpringBootTest
@TestPropertySource(properties = "cloudpulse.scheduler.enabled=false")
class ObserverPublishIntegrationTest {

    @Autowired
    private MonitoredServiceRepository serviceRepository;
    @Autowired
    private StatusEventRepository statusEventRepository;
    @Autowired
    private ServiceStateMachine stateMachine;
    @Autowired
    private PlatformTransactionManager transactionManager;

    private final List<StatusEvent> received = new ArrayList<>();
    private StatusChangeHandler handler;

    @BeforeEach
    void setUp() {
        received.clear();
        StatusEventPublisher publisher = new StatusEventPublisher();
        publisher.register(received::add);
        handler = new StatusChangeHandler(
                statusEventRepository, serviceRepository, stateMachine, publisher);
    }

    private MonitoredService healthyService(String name, String url) {
        MonitoredService service = serviceRepository.save(
                new MonitoredService(name, url, MonitorType.MOCK));
        service.setCurrentStatus(ServiceStatus.HEALTHY);
        return serviceRepository.save(service);
    }

    // A reachable-but-slow result, which is a HEALTHY -> DEGRADED transition (a real change).
    private HealthCheckResult degradedCheckFor(MonitoredService service) {
        HealthCheckResult result = new HealthCheckResult(true, 200, 1500, "slow");
        result.setService(service);
        result.setEvaluatedStatus(ServiceStatus.DEGRADED);
        return result;
    }

    @Test
    void publishesOnlyAfterCommit() {
        MonitoredService service = healthyService("Payment", "http://localhost:8081/health");

        new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> handler.handle(degradedCheckFor(service)));

        assertEquals(1, received.size());
        assertEquals(ServiceStatus.DEGRADED, received.get(0).getNewStatus());
    }

    @Test
    void doesNotPublishWhenTransactionRollsBack() {
        MonitoredService service = healthyService("User", "http://localhost:8082/health");

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            handler.handle(degradedCheckFor(service));
            status.setRollbackOnly();
        });

        assertTrue(received.isEmpty());
    }
}
