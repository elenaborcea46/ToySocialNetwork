package domain;

import java.time.LocalDateTime;

public class FriendRequest extends Entity<Long>{

    private final Long from;
    private final Long to;
    private FriendRequestStatus status;
    private final LocalDateTime date;

    public FriendRequest(Long id, Long from, Long to, FriendRequestStatus status, LocalDateTime date){
        setId(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the sender's identifier
     *
     * @return the sender's ID
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Returns the recipient's identifier.
     *
     * @return the recipient's ID
     */
    public Long getTo() {
        return to;
    }

    /**
     * Returns the current status of the request
     *
     * @return the request status
     */
    public FriendRequestStatus getStatus() {
        return status;
    }

    /**
     * Returns the date and time when the request was created.
     *
     * @return the request creation date
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Updates the status of the friend request.
     *
     * @param status the new request status
     */
    public void setStatus(FriendRequestStatus status) {
        this.status = status;
    }
}
