package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.ServiceStatus;

/**
 * Stage 3 — classify a reachable service by how fast it responded.
 *
 * <p>A response slower than {@link #DEGRADED_THRESHOLD_MS} is {@link ServiceStatus#DEGRADED};
 * otherwise it is {@link ServiceStatus#HEALTHY}. If a previous stage already ruled the
 * service {@link ServiceStatus#DOWN} (unreachable / HTTP error), this stage leaves that
 * decision untouched.</p>
 *
 * <p><b>Integration point (Strategy pattern):</b> the threshold below is a temporary
 * placeholder owned by this milestone. In the full system, Ashwin's
 * {@code HealthEvaluationStrategy} (NormalHealthStrategy / StrictHealthStrategy) decides
 * HEALTHY vs DEGRADED per service. When that lands, replace the constant comparison here
 * with a call to the service's active evaluation strategy.</p>
 */
public class LatencyHandler extends ResultHandler {

    /** Placeholder threshold in milliseconds — to be replaced by the Strategy pattern. */
    static final long DEGRADED_THRESHOLD_MS = 800;

    @Override
    public void handle(HealthCheckResult result) {
        // Availability already ruled on unreachable / error responses — don't override DOWN.
        if (!result.isReachable() || result.getEvaluatedStatus() == ServiceStatus.DOWN) {
            passToNext(result);
            return;
        }

        ServiceStatus status = result.getResponseTimeMs() > DEGRADED_THRESHOLD_MS
                ? ServiceStatus.DEGRADED
                : ServiceStatus.HEALTHY;
        result.setEvaluatedStatus(status);
        passToNext(result);
    }
}
