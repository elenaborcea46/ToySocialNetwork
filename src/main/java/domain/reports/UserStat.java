package domain.reports;

import domain.User;

/**
 * Represents a user and their total number of friends.
 *
 * @param user the ranked user
 * @param numberOfFriends the total number of friends
 */
public record UserStat(
        User user,
        long numberOfFriends
) {
}
