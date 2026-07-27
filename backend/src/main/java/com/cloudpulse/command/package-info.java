/**
 * Command pattern — user and system actions as self-contained objects.
 *
 * <p>Every action CloudPulse can perform is wrapped as a
 * {@link com.cloudpulse.command.MonitoringCommand} with a single {@code execute()}
 * method. Because every action shares that one interface, a caller (a REST controller,
 * the scheduler, or a test) can trigger, queue, or log any action the same way without
 * knowing its concrete details.</p>
 *
 * <p>Available commands:</p>
 * <ul>
 *   <li>{@link com.cloudpulse.command.RunHealthCheckCommand} — check one service, then run the
 *       result through the {@link com.cloudpulse.handler.HealthCheckProcessor} chain and persist it</li>
 *   <li>{@link com.cloudpulse.command.AcknowledgeAlertCommand} — acknowledge an alert (records who and when)</li>
 *   <li>{@link com.cloudpulse.command.ResolveAlertCommand} — resolve an alert</li>
 *   <li>{@link com.cloudpulse.command.EnableMonitoringCommand} /
 *       {@link com.cloudpulse.command.DisableMonitoringCommand} — turn scheduled monitoring on or off</li>
 * </ul>
 *
 * <p><b>Note:</b> commands are lightweight, created per action (not Spring singletons),
 * because each one carries the specific target it acts on (a service or an alert id).</p>
 *
 * <p><b>Owner:</b> Meet Patel — Command pattern (Milestone 2).</p>
 */
package com.cloudpulse.command;
