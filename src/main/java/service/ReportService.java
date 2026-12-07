package service;

import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.reports.FriendSuggestion;
import domain.reports.HistoryEntry;
import domain.reports.StatisticsReport;
import domain.reports.UserStat;
import repository.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ReportService {

    private final Repository<Long, User> userRepository;

    private final Repository<Tuple<Long, Long>, Friendship>
            friendshipRepository;

    private final Repository<Long, FriendRequest>
            friendRequestRepository;

    public ReportService(
            Repository<Long, User> userRepository,
            Repository<Tuple<Long, Long>, Friendship> friendshipRepository,
            Repository<Long, FriendRequest> friendRequestRepository
    ) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
    }

    //public List<HistoryEntry> getHistory(Long userId, LocalDate from, LocalDate to){}

    //public List<UserStat> getTopUsers(int n){}

    //public List<FriendSuggestion> getFriendSuggestions(Long userId){}

    //public StatisticsReport getStatistics(Long userId){}

    private <T> Stream<T> toStream(Iterable<T> elements){
        return StreamSupport.stream(elements.spliterator(), false);
    }

    private Map<Long, User> buildUserMap(){
        return toStream(userRepository.findAll())
                .collect(Collectors.toMap(
                      User::getId,
                      Function.identity()
                ));
    }

    private Map<Long, Set<Long>> buildFriendshipMap(){
        return toStream(friendshipRepository.findAll())
                .flatMap(friendship -> Stream.of(
                        Map.entry(
                             friendship.getIdUser1(),
                             friendship.getIdUser2()
                        ),
                        Map.entry(
                                friendship.getIdUser2(),
                                friendship.getIdUser1()
                        )
                ))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(
                                Map.Entry::getValue,
                                Collectors.toSet()
                        )
                        )

                );
    }
}
