package util.events;

/**
 * Represents a change that occured in the application.
 *
 * @param <T> the type of the affected entity
 */
public class ChangeEvent<T> implements Event {

    private final ChangeEventType type;
    private final T data;

    /**
     * Creates a change event.
     *
     * @param type the type of change
     * @param data the affected entity
     */
    public ChangeEvent(ChangeEventType type, T data) {
        this.type = type;
        this.data = data;
    }

    /**
     * Returns the type of change.
     *
     * @return the change type
     */
    public ChangeEventType getType() {
        return type;
    }

    /**
     * Returns the entity affected by the change.
     *
     * @return the affected entity
     */
    public T getData() {
        return data;
    }

}
