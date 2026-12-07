package domain;

/*
 Represents the possible states of a friend request.
 */
public enum FriendRequestStatus {
    /**
     * The request is waiting foar a response.
     */
    PENDING,

    /**
     * The request has been accepted.
     */
    APPROVED,

    /**
     * The request has been rejected.
     */
    REJECTED
}
