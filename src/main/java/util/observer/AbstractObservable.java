package util.observer;

import util.events.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides a reusable implementation of the
 * Observer design pattern.
 *
 * @param <E> the type of event published
 */
public abstract class AbstractObservable<E extends Event>
        implements Observable<E> {

    private final List<Observer<E>> observers =
            new ArrayList<>();

    @Override
    public void addObserver(Observer<E> observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(E event) {
        for (Observer<E> observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
}