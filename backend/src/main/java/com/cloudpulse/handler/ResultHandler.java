package com.cloudpulse.handler;

import com.cloudpulse.model.HealthCheckResult;

/**
 * Chain of Responsibility — base class.
 *
 * <p>Each concrete handler performs ONE step of processing a {@link HealthCheckResult}
 * and then decides whether to forward the result to the next handler via
 * {@link #passToNext(HealthCheckResult)}. This keeps every processing stage small,
 * independent, and easy to test in isolation.</p>
 *
 * <p>Pipeline order (see {@link HealthCheckProcessor}):
 * validate &rarr; availability &rarr; latency &rarr; status change &rarr; alert.</p>
 */
public abstract class ResultHandler {

    /** The next handler in the chain, or {@code null} if this is the last one. */
    protected ResultHandler next;

    /**
     * Links {@code next} after this handler and returns {@code next} so links can be
     * written fluently: {@code a.setNext(b).setNext(c)}.
     */
    public ResultHandler setNext(ResultHandler next) {
        this.next = next;
        return next;
    }

    /** Perform this handler's step. Implementations call {@link #passToNext} to continue. */
    public abstract void handle(HealthCheckResult result);

    /** Forward the result to the next handler if one is linked. */
    protected void passToNext(HealthCheckResult result) {
        if (next != null) {
            next.handle(result);
        }
    }
}
