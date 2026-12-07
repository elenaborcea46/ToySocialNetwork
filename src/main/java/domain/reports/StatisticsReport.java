package domain.reports;

import java.util.List;

/**
 * Groups the friend request status and monthly friendship statistics.
 *
 * @param requestStats the statistics grouped by request status
 * @param friendshipStats the statistics grouped by year and month
 */
public record StatisticsReport(
        List<RequestStatusStat> requestStats,
        List<MonthlyFriendshipStat> friendshipStats
) {

    public StatisticsReport{
        requestStats = List.copyOf(requestStats);
        friendshipStats = List.copyOf(friendshipStats);
    }
}
