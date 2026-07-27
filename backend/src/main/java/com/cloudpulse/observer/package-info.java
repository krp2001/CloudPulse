/**
 * Observer pattern — notification of service health-state transitions.
 *
 * <p>Whenever a service's status changes, a {@link com.cloudpulse.model.StatusEvent} is
 * published through {@link com.cloudpulse.observer.StatusEventPublisher}, which notifies
 * every registered {@link com.cloudpulse.observer.EventSubscriber} in turn. This lets
 * independent reactions to the same event stay decoupled from the monitoring engine and
 * from each other.</p>
 *
 * <p>Available subscribers:</p>
 * <ul>
 *   <li>{@link com.cloudpulse.observer.DashboardUpdateObserver} — refreshes the latest
 *       known status per service for the React dashboard</li>
 *   <li>{@link com.cloudpulse.observer.AlertObserver} — notes unhealthy transitions
 *       (DEGRADED/DOWN) worth alerting on</li>
 *   <li>{@link com.cloudpulse.observer.EventHistoryObserver} — appends the event to an
 *       in-memory chronological timeline</li>
 * </ul>
 *
 * <p><b>Note:</b> these observers keep lightweight in-memory records for demonstration
 * and testing only. Durable persistence of alerts and event history is owned by the
 * handler and repository packages.</p>
 *
 * <p><b>Owner:</b> Pavithra Prasad — Observer pattern (Milestone 2).</p>
 */
package com.cloudpulse.observer;
