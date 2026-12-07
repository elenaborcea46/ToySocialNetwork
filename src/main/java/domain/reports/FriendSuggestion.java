package domain.reports;

import domain.User;

/**
 * Represents a friendship suggestion based on mutual friends.
 *
 * @param user the suggested user
 * @param numberOfMutualFriends the number of mutual friends
 */
public record FriendSuggestion(
        User user,
        long numberOfMutualFriends
) {
}
