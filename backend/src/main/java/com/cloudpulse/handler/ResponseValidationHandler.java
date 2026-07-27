package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;

import java.time.Instant;

/**
 * Stage 1 — validate the response before any evaluation happens.
 *
 * <p>Rejects results that cannot be processed at all (no result object, or no
 * associated service) by stopping the chain. Otherwise it makes sure the result
 * carries a timestamp and hands off to the next stage.</p>
 */
public class ResponseValidationHandler extends ResultHandler {

    @Override
    public void handle(HealthCheckResult result) {
        if (result == null || result.getService() == null) {
            // Nothing meaningful we can do with an unattached result — stop the chain.
            return;
        }
        if (result.getCheckedAt() == null) {
            result.setCheckedAt(Instant.now());
        }
        passToNext(result);
    }
}
