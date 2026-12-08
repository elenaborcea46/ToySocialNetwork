package service;

import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.reports.*;
import exceptions.ValidationException;
import repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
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


    /**
     * Checks whether an activity occurred within
     * the specified inclusive date range.
     *
     * @param dateTime the activity date and time
     * @param from the start date
     * @param to the end date
     * @return true if the activity is within the specified period
     */
    private boolean isInPeriod(
            LocalDateTime dateTime,
            LocalDate from,
            LocalDate to
    ){
        LocalDate date = dateTime.toLocalDate();

        return !date.isBefore(from) && !date.isAfter(to);
    }

    /**
     * Generates the chronological activity history of
     * a user within the specified date range.
     *
     * @param userId the current user's ID
     * @param from the start date, inclusive
     * @param to the end date, inclusive
     * @return the chronological list of activities
     */
    public List<HistoryEntry> getHistory(Long userId, LocalDate from, LocalDate to){


       if(userId == null || userId <= 0){
           throw new ValidationException("Current user ID cannot be null or less than zero.");
       }


       if(from == null || to == null){
           throw new ValidationException("From or To cannot be null.");
       }

       if(from.isAfter(to)){
           throw new ValidationException("Start date cannot be after end date.");
       }

        Map<Long, User> usersById = buildUserMap();

        if(!usersById.containsKey(userId)){
            throw new ValidationException("Current user does not exist.");
        }


       //Build friendship history
       Stream<HistoryEntry> friendshipHistory = toStream(friendshipRepository.findAll())
               .filter(friendship -> friendship.getIdUser1().equals(userId)
                                                || friendship.getIdUser2().equals(userId))
               .filter(friendship -> isInPeriod(friendship.getFriendsFrom(), from, to))
               .map(friendship -> {
                   Long otherUserId = friendship.getIdUser1().equals(userId)
                                      ? friendship.getIdUser2()
                                      : friendship.getIdUser1();

                   HistoryEntry entry = new HistoryEntry(
                                   friendship.getFriendsFrom(),
                                   ActivityType.FRIENDSHIP_CREATED,
                                   usersById.get(otherUserId),
                                   null
                   );

                   return entry;
               });

        //Build friend request history
        Stream<HistoryEntry> requestHistory =
                toStream(friendRequestRepository.findAll())
                        .filter(request ->
                                 request.getFrom().equals(userId)
                                 || request.getTo().equals(userId))
                        .filter(request -> isInPeriod(request.getDate(), from, to))
                        .map(request -> {
                            boolean sent = request.getFrom().equals(userId);

                            Long otherUserId = sent
                                              ? request.getTo()
                                              : request.getFrom();

                            ActivityType activityType = sent
                                                        ? ActivityType.REQUEST_SENT
                                                        : ActivityType.REQUEST_RECEIVED;
                            HistoryEntry entry = new HistoryEntry(
                                    request.getDate(),
                                    activityType,
                                    usersById.get(otherUserId),
                                    request.getStatus()
                            );

                            return entry;
                        });

        //Combine, sort and collect both histories
        return Stream.concat(friendshipHistory, requestHistory)
                .sorted(Comparator.comparing(HistoryEntry::date))
                .collect(Collectors.toList());


    }

    /**
     * Generates a ranking of the top N users based on
     * their number of friends.
     * Users with the same number of friends are ordered
     * alphabetically by last name and first name.
     *
     * @param n the maximum number of users to return
     * @return the sorted list of user statistics
     * @throws ValidationException if n is not positive
     */
    public List<UserStat> getTopUsers(int n){

        if(n <= 0){
            throw new ValidationException("The number of users must be positive.");
        }

        Map<Long, Set<Long>> friendshipMap = buildFriendshipMap();

        return toStream(userRepository.findAll())
                .map(user -> new UserStat(
                        user,
                        friendshipMap
                                .getOrDefault(user.getId(), Set.of())
                                .size()
                ))
                .sorted(
                        Comparator.comparingLong(UserStat::numberOfFriends)
                                .reversed()
                                .thenComparing(stat -> stat.user().getLastName())
                                .thenComparing(stat -> stat.user().getFirstName())
                )
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Generates friend suggestions for the specified user
     * based on their friends' connections.
     *
     * The current user and existing friends are excluded.
     * Suggestions are sorted by the number of mutual friends
     * in descending order.
     *
     * @param userId the current user's ID
     * @return the sorted list of friend suggestions
     * @throws ValidationException if the user ID is invalid
     *         or the user does not exist
     */
    public List<FriendSuggestion> getFriendSuggestions(Long userId){
        if (userId == null || userId <= 0) {
            throw new ValidationException(
                    "Current user ID must be positive."
            );
        }

        Map<Long, User> usersById = buildUserMap();

        if (!usersById.containsKey(userId)) {
            throw new ValidationException(
                    "Current user does not exist."
            );
        }

        //Build the friendship graph
        Map<Long, Set<Long>> friendshipMap = buildFriendshipMap();

        //Get the current user's friends
        Set<Long> currentFriends = friendshipMap.getOrDefault(userId, Set.of());

        //Count mutual friends for each candidate
        Map<Long, Long> commonFriendsCount =
                currentFriends.stream()
                        .flatMap(friendId -> friendshipMap
                                .getOrDefault(friendId, Set.of())
                                .stream())
                        .filter(candidateId -> !candidateId.equals(userId) && !currentFriends.contains(candidateId))
                        .collect(Collectors.groupingBy(
                                Function.identity(),
                                Collectors.counting()
                        ));

        //Transform candidates into records and sort them
        return commonFriendsCount.entrySet().stream()
                .map(entry -> new FriendSuggestion(
                        usersById.get(entry.getKey()),
                        entry.getValue()
                ))
                .sorted(
                        Comparator.comparingLong(
                                FriendSuggestion::numberOfMutualFriends
                        )
                                .reversed()
                                .thenComparing(suggestion ->
                                        suggestion.user().getLastName())
                                .thenComparing(suggestion ->
                                        suggestion.user().getFirstName()
                                )


                )
                .collect(Collectors.toList());
     }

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
