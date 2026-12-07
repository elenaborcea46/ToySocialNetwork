package domain.reports;

import domain.FriendRequestStatus;
import domain.User;

import java.time.LocalDateTime;

/**
 * Represents an activity in a user's history.
 *
 * @param date the date and time of the activity
 * @param activityType the type of the activity
 * @param user the other user involved
 * @param status the request status, or null for a friendship
 */
public record HistoryEntry(LocalDateTime date,
                           ActivityType activityType,
                           User user,
                           FriendRequestStatus status
) {
}
