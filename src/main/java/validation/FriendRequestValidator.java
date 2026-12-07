package validation;

import domain.FriendRequest;
import exceptions.ValidationException;

/**
 * Validates friend request entities.
 *
 * Ensures that the identifiers, status and creation date
 * satisfy the required validation rules.
 */
public class FriendRequestValidator implements Validator<FriendRequest> {

    /**
     * Validates the specified friend request.
     *
     * @param request the friend request to validate
     * @throws ValidationException if the request contains invalid data
     */
    @Override
    public void validate(FriendRequest request) {

        if (request == null) {
            throw new ValidationException(
                    "Friend request cannot be null."
            );
        }

        if (request.getId() != null && request.getId() <= 0) {
            throw new ValidationException(
                    "Friend request ID must be positive."
            );
        }

        if (request.getFrom() == null || request.getFrom() <= 0) {
            throw new ValidationException(
                    "Sender ID must be positive and cannot be null."
            );
        }

        if (request.getTo() == null || request.getTo() <= 0) {
            throw new ValidationException(
                    "Recipient ID must be positive and cannot be null."
            );
        }

        if (request.getFrom().equals(request.getTo())) {
            throw new ValidationException(
                    "A user cannot send a friend request to themselves."
            );
        }

        if (request.getStatus() == null) {
            throw new ValidationException(
                    "Friend request status cannot be null."
            );
        }

        if (request.getDate() == null) {
            throw new ValidationException(
                    "Friend request date cannot be null."
            );
        }
    }
}