/**
 * Chain of Responsibility — processing pipeline for health-check results.
 *
 * <p>After a monitor produces a {@link com.cloudpulse.model.HealthCheckResult}, that
 * result is pushed through an ordered chain of small, single-purpose handlers. Each one
 * extends {@link com.cloudpulse.handler.ResultHandler}, does exactly one job, and then
 * forwards the result to the next handler (or stops the chain). This keeps every stage
 * independent and unit-testable, and makes the processing order easy to see and change.</p>
 *
 * <p>Pipeline order:</p>
 * <ol>
 *   <li>{@link com.cloudpulse.handler.ResponseValidationHandler} — reject results we cannot process</li>
 *   <li>{@link com.cloudpulse.handler.AvailabilityHandler} — unreachable / HTTP error &rarr; DOWN</li>
 *   <li>{@link com.cloudpulse.handler.LatencyHandler} — fast &rarr; HEALTHY, slow &rarr; DEGRADED</li>
 *   <li>{@link com.cloudpulse.handler.StatusChangeHandler} — record a StatusEvent only when the status changes</li>
 *   <li>{@link com.cloudpulse.handler.AlertCreationHandler} — raise alerts, or resolve them on recovery</li>
 * </ol>
 *
 * <p><b>How to use it:</b> don't build the chain by hand — inject
 * {@link com.cloudpulse.handler.HealthCheckProcessor} and call {@code process(result)}.
 * It assembles the chain once and is the single entry point for the whole package.</p>
 *
 * <p><b>Owner:</b> Meet Patel — Chain of Responsibility pattern (Milestone 2).</p>
 */
package com.cloudpulse.handler;
