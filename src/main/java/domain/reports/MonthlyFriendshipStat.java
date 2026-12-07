package domain.reports;

import java.time.YearMonth;

/**
 * Represents the number of friendships created in a given month.
 *
 * @param month the year and month
 * @param numberOfFriendships the number of new friendships
 */
public record MonthlyFriendshipStat(
        YearMonth month,
        long numberOfFriendships
) {
}
