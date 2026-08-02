package com.cloudpulse.observer;

import com.cloudpulse.model.StatusEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer pattern — the subject. Holds every registered {@link EventSubscriber} and
 * notifies all of them whenever a {@link StatusEvent} is published, so the components
 * that react to a health-state transition (dashboard, alerts, history) stay decoupled
 * from whatever produced the event.
 */
@Component
public class StatusEventPublisher {

    private final List<EventSubscriber> subscribers = new ArrayList<>();

    /** Adds a subscriber that will be notified on every future {@link #publish(StatusEvent)}. */
    public void register(EventSubscriber subscriber) {
        subscribers.add(subscriber);
    }

    /** Notifies every registered subscriber, in registration order, of the given event. */
    public void publish(StatusEvent event) {
        for (EventSubscriber subscriber : subscribers) {
            subscriber.onEvent(event);
        }
    }
}
