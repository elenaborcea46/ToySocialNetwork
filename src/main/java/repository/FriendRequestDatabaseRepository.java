package repository;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import exceptions.RepositoryException;
import validation.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Database repository responsible for managing friend requests in PostgreSQL.
 */
public class FriendRequestDatabaseRepository implements Repository<Long, FriendRequest>{

    private final String url;
    private final String user;
    private final String password;
    private final Validator<FriendRequest> validator;

    /**
     * Creates a database repository for friend requests.
     *
     * @param url the database connection URL
     * @param user the database username
     * @param password the database password
     * @param validator the friend request validator
     */
    public FriendRequestDatabaseRepository(String url, String user, String password,  Validator<FriendRequest> validator) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.validator = validator;
    }

    /**
     * Converts the current row of a ResultSet into
     * a FriendRequest entity.
     *
     * @param resultSet the result set positioned on a valid row
     * @return the reconstructed friend request
     * @throws SQLException if a database access error occurs
     */
    private FriendRequest extractEntity(ResultSet resultSet)
            throws SQLException {

        Long id = resultSet.getLong("id");

        Long from = resultSet.getLong("from_id");

        Long to = resultSet.getLong("to_id");

        FriendRequestStatus status =
                FriendRequestStatus.valueOf(
                        resultSet.getString("status")
                );

        LocalDateTime date =
                resultSet.getTimestamp("date").toLocalDateTime();

        FriendRequest request =
                new FriendRequest(id, from, to, status, date);

        validator.validate(request);

        return request;
    }

    /**
     * Finds a friend request by its identifier.
     *
     * @param id the friend request identifier
     * @return an Optional containing the request if found,
     *         or an empty Optional otherwise
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Optional<FriendRequest> findOne(Long id) {

        if (id == null) {
            throw new RepositoryException("ID cannot be null.");
        }

        String sql = "SELECT * FROM friend_requests WHERE id = ?";

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(extractEntity(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositoryException(
                    "Error finding friend request: " + e.getMessage()
            );
        }
    }


    /**
     * Returns all friend requests stored in the database.
     *
     * @return an iterable containing all friend requests
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<FriendRequest> findAll() {

        List<FriendRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM friend_requests ORDER BY id";

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                requests.add(extractEntity(resultSet));
            }

            return requests;

        } catch (SQLException e) {
            throw new RepositoryException(
                    "Error retrieving friend requests: " + e.getMessage()
            );
        }
    }


    /**
     * Saves a new friend request in the database.
     *
     * @param request the friend request to save
     * @return an empty Optional if the request was saved successfully,
     *         or an Optional containing the request otherwise
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Optional<FriendRequest> save(FriendRequest request) {

        validator.validate(request);

        if (request.getId() != null) {
            return Optional.of(request);
        }

        String sql = """
            INSERT INTO friend_requests
                (from_id, to_id, status, date)
            VALUES (?, ?, ?, ?)
            RETURNING id
            """;

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, request.getFrom());
            statement.setLong(2, request.getTo());
            statement.setString(3, request.getStatus().name());
            statement.setTimestamp(
                    4, Timestamp.valueOf(request.getDate())
            );

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    request.setId(resultSet.getLong("id"));

                    return Optional.empty();
                }

                return Optional.of(request);
            }

        } catch (SQLException e) {
            throw new RepositoryException(
                    "Error saving friend request: " + e.getMessage()
            );
        }
    }


    /**
     * Deletes a friend request by its identifier.
     *
     * @param id the identifier of the request to delete
     * @return an Optional containing the deleted request,
     *         or an empty Optional if the request does not exist
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Optional<FriendRequest> delete(Long id) {

        if (id == null) {
            throw new RepositoryException("ID cannot be null.");
        }

        String sql = """
            DELETE FROM friend_requests
            WHERE id = ?
            RETURNING *
            """;

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(extractEntity(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositoryException(
                    "Error deleting friend request: " + e.getMessage()
            );
        }
    }


    /**
     * Updates the status of an existing friend request.
     *
     * @param request the friend request containing the new status
     * @return an empty Optional if the update was successful,
     *         or an Optional containing the request otherwise
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Optional<FriendRequest> update(FriendRequest request) {

        validator.validate(request);

        if (request.getId() == null) {
            throw new RepositoryException("ID cannot be null.");
        }

        String sql = """
            UPDATE friend_requests
            SET status = ?
            WHERE id = ?
            """;

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, request.getStatus().name());
            statement.setLong(2, request.getId());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                return Optional.of(request);
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RepositoryException(
                    "Error updating friend request: " + e.getMessage()
            );
        }
    }


    /**
     * Returns all friend requests received by the specified user.
     *
     * @param userId the recipient's identifier
     * @return a list of received friend requests
     * @throws RepositoryException if a database access error occurs
     */
    public List<FriendRequest> findReceivedRequests(Long userId) {

        if (userId == null || userId <= 0) {
            throw new RepositoryException("Invalid user ID.");
        }

        List<FriendRequest> requests = new ArrayList<>();

        String sql = """
            SELECT *
            FROM friend_requests
            WHERE to_id = ?
            ORDER BY date DESC, id DESC
            """;

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    requests.add(extractEntity(resultSet));
                }

                return requests;
            }

        } catch (SQLException e) {
            throw new RepositoryException(
                    "Error retrieving received friend requests: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Checks whether a pending friend request exists between two users,
     * regardless of its direction.
     *
     * @param id1 the first user's identifier
     * @param id2 the second user's identifier
     * @return true if a pending request exists, false otherwise
     * @throws RepositoryException if a database access error occurs
     */
   public boolean existsPendingRequest(Long id1, Long id2){
        if(id1 == null || id2 == null || id1<=0 || id2<=0){
            throw new RepositoryException("Invalid user IDs.");
        }

        String sql = """
                SELECT EXISTS(
                 SELECT 1
                 FROM friend_requests
                 WHERE status = 'PENDING'
                  AND (
                     (from_id = ? AND to_id = ?)
                     OR
                     (from_id = ? AND to_id = ?)
                  )
                )
                """;

       try (Connection connection =
                    DriverManager.getConnection(url, user, password);
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

           statement.setLong(1, id1);
           statement.setLong(2, id2);

           statement.setLong(3, id2);
           statement.setLong(4, id1);

           try (ResultSet resultSet = statement.executeQuery()) {

               return resultSet.next() && resultSet.getBoolean(1);
           }

       } catch (SQLException e) {
           throw new RepositoryException(
                   "Error checking pending friend requests: "
                           + e.getMessage()
           );
       }
   }
}
