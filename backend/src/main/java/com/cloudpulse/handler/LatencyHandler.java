package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;
import com.cloudpulse.model.ServiceStatus;

// Step 3: for a reachable service, decide HEALTHY or DEGRADED based on speed.
// NOTE: this fixed threshold is a temporary placeholder. Later it will be
// replaced by Ashwin's Strategy pattern (Normal/Strict evaluation), which
// picks the threshold per service.
public class LatencyHandler extends ResultHandler {

    // Responses slower than this (in ms) count as DEGRADED for now.
    static final long DEGRADED_THRESHOLD_MS = 800;

    @Override
    public void handle(HealthCheckResult result) {
        // If an earlier step already marked it DOWN, leave that alone.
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
