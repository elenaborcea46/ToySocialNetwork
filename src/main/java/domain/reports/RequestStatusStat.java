package domain.reports;


import domain.FriendRequestStatus;

/**
 * Represents the number of friend requests with a given status.
 *
 * @param status the friend request status
 * @param numberOfRequests the number of requests with this status
 */
public record RequestStatusStat(
        FriendRequestStatus status,
        long numberOfRequests
) {
}
