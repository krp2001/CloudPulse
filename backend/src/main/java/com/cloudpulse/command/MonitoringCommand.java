package com.cloudpulse.command;

/**
 * Command pattern — the common interface for every user/system action in CloudPulse
 * (run a check, acknowledge an alert, resolve an alert, enable/disable monitoring).
 *
 * <p>Wrapping each action as an object with a uniform {@link #execute()} entry point
 * lets callers (a REST controller, the scheduler, a test) trigger, queue, or log any
 * action the same way, without knowing its concrete details.</p>
 */
public interface MonitoringCommand {
    void execute();
}
