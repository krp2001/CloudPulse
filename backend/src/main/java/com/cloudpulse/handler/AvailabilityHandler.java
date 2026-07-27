package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.ServiceStatus;

/**
 * Stage 2 — decide availability.
 *
 * <p>If the service could not be reached, or it answered with an HTTP error status
 * ({@code >= 400}), it is considered {@link ServiceStatus#DOWN}. The result is still
 * forwarded down the chain so the status-change and alert stages can react to the
 * outage — only the latency stage is effectively skipped (see {@link LatencyHandler}).</p>
 */
public class AvailabilityHandler extends ResultHandler {

    @Override
    public void handle(HealthCheckResult result) {
        boolean httpError = result.isReachable() && result.getHttpStatus() >= 400;
        if (!result.isReachable() || httpError) {
            result.setEvaluatedStatus(ServiceStatus.DOWN);
        }
        passToNext(result);
    }
}
