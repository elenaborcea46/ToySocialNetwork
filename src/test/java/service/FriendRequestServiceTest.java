package service;

import domain.*;
import exceptions.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.FriendRequestDatabaseRepository;
import repository.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class FriendRequestServiceTest {

    @Mock
    private Repository<Long, User> userRepository;

    @Mock
    private Repository<Tuple<Long,Long>, Friendship> friendshipRepository;

    @Mock
    private FriendRequestDatabaseRepository friendRequestRepository;

    private FriendRequestService friendRequestService;

    @BeforeEach
    void setUp(){
        friendRequestService = new FriendRequestService(
                userRepository,
                friendshipRepository,
                friendRequestRepository
        );
    }

    /**
     * Verifies that a user cannot send a friend request
     * to themselves.
     */
    @Test
    void testSendRequestToSelf() {
        //Arrange
        Long userId = 1L;

        //Act & Assert
        assertThrows(ValidationException.class,
                () -> friendRequestService.sendRequest(userId, userId));


        verify(friendRequestRepository, never()).save(any(FriendRequest.class));
    }

    /**
     * Verifies that a duplicate pending friend request
     * cannot be sent between the same two users.
     */
    @Test
    void testDuplicatePendingRequest(){
        //Arrange
        Long fromId = 1L;
        Long toId = 2L;

        User ana = new User(fromId, "Ana", "Pop");
        User maria = new User(toId, "Maria", "Ionescu");

        when(userRepository.findOne(fromId))
                .thenReturn(Optional.of(ana));

        when(userRepository.findOne(toId))
                .thenReturn(Optional.of(maria));

        when(friendshipRepository.findOne(
                new Tuple<>(fromId, toId)))
                .thenReturn(Optional.empty());

        when(friendRequestRepository.existsPendingRequest(fromId, toId))
                .thenReturn(true);

        //Act & Assert
        assertThrows(
              ValidationException.class,
                () -> friendRequestService.sendRequest(fromId, toId)
        );

        verify(friendRequestRepository).existsPendingRequest(fromId, toId);

        verify(friendRequestRepository, never()).save(any(FriendRequest.class));
    }


    /**
     * Verifies that accepting a pending friend request
     * changes its status to APPROVED and creates a friendship.
     */
    @Test
    void testAcceptRequest() {

        // Arrange
        Long requestId = 10L;
        Long fromId = 1L;
        Long toId = 2L;

        FriendRequest request = new FriendRequest(
                requestId,
                fromId,
                toId,
                FriendRequestStatus.PENDING,
                LocalDateTime.now()
        );

        when(friendRequestRepository.findOne(requestId))
                .thenReturn(Optional.of(request));

        when(friendshipRepository.findOne(
                new Tuple<>(fromId, toId)))
                .thenReturn(Optional.empty());

        when(friendshipRepository.save(any(Friendship.class)))
                .thenReturn(Optional.empty());

        when(friendRequestRepository.update(any(FriendRequest.class)))
                .thenReturn(Optional.empty());

        // Act
        friendRequestService.acceptRequest(requestId, toId);

        // Assert
        assertEquals(
                FriendRequestStatus.APPROVED,
                request.getStatus()
        );

        verify(friendshipRepository)
                .save(any(Friendship.class));

        verify(friendRequestRepository)
                .update(request);
    }


    /**
     * Verifies that rejecting a pending friend request
     * changes its status to REJECTED without creating
     * a friendship.
     */
    @Test
    void testRejectRequest() {

        // Arrange
        Long requestId = 10L;
        Long fromId = 1L;
        Long toId = 2L;

        FriendRequest request = new FriendRequest(
                requestId,
                fromId,
                toId,
                FriendRequestStatus.PENDING,
                LocalDateTime.now()
        );

        when(friendRequestRepository.findOne(requestId))
                .thenReturn(Optional.of(request));

        when(friendRequestRepository.update(any(FriendRequest.class)))
                .thenReturn(Optional.empty());

        // Act
        friendRequestService.rejectRequest(requestId, toId);

        // Assert
        assertEquals(
                FriendRequestStatus.REJECTED,
                request.getStatus()
        );

        verify(friendRequestRepository)
                .update(request);

        verify(friendshipRepository, never())
                .save(any(Friendship.class));
    }
}
