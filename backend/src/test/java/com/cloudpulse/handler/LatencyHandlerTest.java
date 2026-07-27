package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.ServiceStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LatencyHandlerTest {

    private final LatencyHandler handler = new LatencyHandler();

    @Test
    void fastResponse_isHealthy() {
        HealthCheckResult result = new HealthCheckResult(true, 200, 100, "UP");
        handler.handle(result);
        assertEquals(ServiceStatus.HEALTHY, result.getEvaluatedStatus());
    }

    @Test
    void slowResponse_isDegraded() {
        HealthCheckResult result = new HealthCheckResult(true, 200, 2000, "slow");
        handler.handle(result);
        assertEquals(ServiceStatus.DEGRADED, result.getEvaluatedStatus());
    }

    @Test
    void alreadyDown_isNotOverwritten() {
        HealthCheckResult result = new HealthCheckResult(false, 0, 0, "unreachable");
        result.setEvaluatedStatus(ServiceStatus.DOWN);
        handler.handle(result);
        assertEquals(ServiceStatus.DOWN, result.getEvaluatedStatus());
    }
}
