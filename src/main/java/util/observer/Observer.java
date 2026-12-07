package util.observer;

import util.events.Event;

/**
 * Represents an observer that receives event notifications.
 *
 * @param <E> the type of event received by the observer
 */
public interface Observer<E extends Event> {

    /**
     * Called when the observable object publishes an event.
     *
     * @param event the event describing the change
     */
    void update(E event);
}
