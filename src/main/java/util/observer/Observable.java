package util.observer;

import util.events.Event;

/**
 * Represents an observable object that allows observers
 * to subscribe and receive event notifications.
 *
 * @param <E> the type of event published
 */
public interface Observable<E extends Event> {

    /**
     * Registers an observer.
     *
     * @param observer the observer to register
     */
    void addObserver(Observer<E> observer);

    /**
     * Unregisters an observer.
     *
     * @param observer the observer to unregister
     */
    void removeObserver(Observer<E> observer);

    /**
     * Notifies all registered observers about an event.
     *
     * @param event the event to publish
     */
    void notifyObservers(E event);
}
