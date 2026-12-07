package service;

import domain.*;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import repository.FriendRequestDatabaseRepository;
import repository.Repository;
import util.events.ChangeEvent;
import util.events.ChangeEventType;
import util.observer.AbstractObservable;

import java.time.LocalDateTime;
import java.util.List;

public class FriendRequestService extends AbstractObservable<ChangeEvent<?>> {

    private final Repository<Long, User> userRepository;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepository;
    private final FriendRequestDatabaseRepository friendRequestRepository;

    /**
     * Creates a service for managing friend requests.
     *
     * @param userRepository the user repository
     * @param friendshipRepository the friendship repository
     * @param friendRequestRepository the friend request repository
     */
    public FriendRequestService(
            Repository<Long, User> userRepository,
            Repository<Tuple<Long, Long>, Friendship> friendshipRepository,
            FriendRequestDatabaseRepository friendRequestRepository) {

        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
    }


    /**
     * Sends a friend request from one user to another.
     *
     * @param fromId the sender's identifier
     * @param toId the recipient's identifier
     * @throws ValidationException if a business rule is violated
     * @throws RepositoryException if the request cannot be saved
     */
    public void sendRequest(Long fromId, Long toId){

        if(fromId == null || toId == null || fromId <= 0 || toId <= 0){
            throw new ValidationException("Invalid user IDs.");
        }

        if(fromId.equals(toId)){
            throw new ValidationException("You cannot send a friend request to yourself.");
        }

        if(userRepository.findOne(fromId).isEmpty()){
            throw new ValidationException("Sender does not exist.");
        }

        if(userRepository.findOne(toId).isEmpty()){
            throw new ValidationException("Receiver does not exist.");
        }

        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        Tuple<Long, Long> friendshipId = new Tuple<>(firstId, secondId);

        if(friendshipRepository.findOne(friendshipId).isPresent()){
            throw new ValidationException("These users are already friends.");
        }

        if(friendRequestRepository.existsPendingRequest(fromId, toId)){
            throw new ValidationException("A pending friend request already exists.");
        }

        FriendRequest request = new FriendRequest(null, fromId, toId, FriendRequestStatus.PENDING, LocalDateTime.now());

        if(friendRequestRepository.save(request).isPresent()){
            throw new RepositoryException("The friend request could not be saved.");
        }

        notifyObservers(
                new ChangeEvent<>(ChangeEventType.ADD, request)
        );

    }

    /**
     * Validates that a friend request exists, is pending
     * and belongs to the specified recipient.
     *
     * @param requestId the friend request identifier
     * @param currentUserId the current user's identifier
     * @return the validated friend request
     * @throws ValidationException if a business rule is violated
     */
    private FriendRequest validatePendingRequest(
            Long requestId, Long currentUserId) {

        if (requestId == null || requestId <= 0
                || currentUserId == null || currentUserId <= 0) {

            throw new ValidationException("Invalid IDs.");
        }

        FriendRequest request = friendRequestRepository
                .findOne(requestId)
                .orElseThrow(() -> new ValidationException(
                        "Friend request does not exist."
                ));

        if (!request.getTo().equals(currentUserId)) {
            throw new ValidationException(
                    "Only the recipient can respond to this request."
            );
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new ValidationException(
                    "This friend request has already been processed."
            );
        }

        return request;
    }

    /**
     * Accepts a pending friend request and creates
     * a friendship between the sender and the recipient.
     *
     * @param requestId the friend request identifier
     * @param currentUserId the recipient's identifier
     * @throws ValidationException if a business rule is violated
     * @throws RepositoryException if a persistence operation fails
     */
    public void acceptRequest(Long requestId, Long currentUserId) {

        FriendRequest request =
                validatePendingRequest(requestId, currentUserId);

        Long firstId = Math.min(request.getFrom(), request.getTo());
        Long secondId = Math.max(request.getFrom(), request.getTo());

        Tuple<Long, Long> friendshipId =
                new Tuple<>(firstId, secondId);

        if (friendshipRepository.findOne(friendshipId).isPresent()) {
            throw new ValidationException(
                    "These users are already friends."
            );
        }

        Friendship friendship = new Friendship(
                firstId,
                secondId,
                LocalDateTime.now()
        );

        if (friendshipRepository.save(friendship).isPresent()) {
            throw new RepositoryException(
                    "The friendship could not be created."
            );
        }

        request.setStatus(FriendRequestStatus.APPROVED);

        if (friendRequestRepository.update(request).isPresent()) {
            throw new RepositoryException(
                    "The friend request could not be updated."
            );
        }

        notifyObservers(
                new ChangeEvent<>(ChangeEventType.UPDATE, request)
        );
    }

    /**
     * Rejects a pending friend request.
     *
     * @param requestId the friend request identifier
     * @param currentUserId the recipient's identifier
     * @throws ValidationException if a business rule is violated
     * @throws RepositoryException if the request cannot be updated
     */
    public void rejectRequest(Long requestId, Long currentUserId) {

        FriendRequest request =
                validatePendingRequest(requestId, currentUserId);

        request.setStatus(FriendRequestStatus.REJECTED);

        if (friendRequestRepository.update(request).isPresent()) {
            throw new RepositoryException(
                    "The friend request could not be rejected."
            );
        }

        notifyObservers(
                new ChangeEvent<>(ChangeEventType.UPDATE, request)
        );
    }

    /**
     * Returns all friend requests received by a user.
     *
     * @param userId the recipient's identifier
     * @return the list of received friend requests
     * @throws ValidationException if the user does not exist
     */
    public List<FriendRequest> getReceivedRequests(Long userId){
        if (userId == null || userId <= 0) {
            throw new ValidationException("Invalid user ID.");
        }

        if (userRepository.findOne(userId).isEmpty()) {
            throw new ValidationException("User does not exist.");
        }

        return friendRequestRepository.findReceivedRequests(userId);
    }


}
