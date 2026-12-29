package controller;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import domain.User;

import exceptions.RepositoryException;
import exceptions.ValidationException;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import service.ReportService;
import service.UserService;
import service.FriendshipService;
import service.FriendRequestService;

import util.events.ChangeEvent;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Main controller of the social network application.
 *
 * Manages users, friendships, friend requests,
 * pagination and observer notifications.
 */
public class MainController
        implements Observer<ChangeEvent<?>> {


    // SERVICES

    private UserService userService;

    private FriendshipService friendshipService;

    private FriendRequestService friendRequestService;

    private ReportService reportService;


    // =========================
    // CURRENT USER
    // =========================

    @FXML
    private ComboBox<User> currentUserComboBox;

    //Reports
    @FXML
    private Button reportsButton;


    // =========================
    // USERS TABLE
    // =========================

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, Long> userIdColumn;

    @FXML
    private TableColumn<User, String> userFirstNameColumn;

    @FXML
    private TableColumn<User, String> userLastNameColumn;

    @FXML
    private Button previousUsersButton;

    @FXML
    private Button nextUsersButton;

    @FXML
    private Label usersPageLabel;

    @FXML
    private Button addUserButton;

    @FXML
    private Button editUserButton;

    @FXML
    private Button deleteUserButton;

    @FXML
    private Button sendRequestButton;


    // =========================
    // FRIENDS TABLE
    // =========================

    @FXML
    private TableView<User> friendsTable;

    @FXML
    private TableColumn<User, Long> friendIdColumn;

    @FXML
    private TableColumn<User, String> friendFirstNameColumn;

    @FXML
    private TableColumn<User, String> friendLastNameColumn;

    @FXML
    private Button previousFriendsButton;

    @FXML
    private Button nextFriendsButton;

    @FXML
    private Label friendsPageLabel;

    @FXML
    private Button removeFriendButton;


    // =========================
    // FRIEND REQUESTS TABLE
    // =========================

    @FXML
    private TableView<FriendRequest> requestsTable;

    @FXML
    private TableColumn<FriendRequest, Long> requestIdColumn;

    @FXML
    private TableColumn<FriendRequest, String> requestFromColumn;

    @FXML
    private TableColumn<FriendRequest, LocalDateTime>
            requestDateColumn;

    @FXML
    private TableColumn<FriendRequest, FriendRequestStatus>
            requestStatusColumn;

    @FXML
    private Button acceptRequestButton;

    @FXML
    private Button rejectRequestButton;


    // =========================
    // OBSERVABLE LISTS
    // =========================

    private final ObservableList<User> usersModel =
            FXCollections.observableArrayList();

    private final ObservableList<User> friendsModel =
            FXCollections.observableArrayList();

    private final ObservableList<User> currentUsersModel =
            FXCollections.observableArrayList();

    private final ObservableList<FriendRequest> requestsModel =
            FXCollections.observableArrayList();


    // =========================
    // PAGINATION
    // =========================

    private int usersPageNumber = 0;

    private int friendsPageNumber = 0;

    private int pageSize = 5;

    private boolean refreshingCurrentUsers = false;


    // =========================
    // INITIALIZATION
    // =========================

    /**
     * Initializes the graphical components.
     */
    @FXML
    private void initialize() {

        initializeUsersTable();

        initializeFriendsTable();

        initializeRequestsTable();

        initializeCurrentUserComboBox();

        initializeButtons();
    }


    /**
     * Configures the controller and registers it
     * as an observer of the services.
     *
     * @param userService the user service
     * @param friendshipService the friendship service
     * @param friendRequestService the friend request service
     * @param reportService the report service
     * @param pageSize the number of elements per page
     */
    public void setServices(
            UserService userService,
            FriendshipService friendshipService,
            FriendRequestService friendRequestService,
            ReportService reportService,
            int pageSize) {

        if (pageSize <= 0) {
            throw new IllegalArgumentException(
                    "Page size must be positive."
            );
        }

        this.userService = userService;
        this.friendshipService = friendshipService;
        this.friendRequestService = friendRequestService;
        this.reportService = reportService;
        this.pageSize = pageSize;

        userService.addObserver(this);

        friendshipService.addObserver(this);

        friendRequestService.addObserver(this);

        refreshAll();
    }


    private void initializeUsersTable() {

        userIdColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getId()
                )
        );

        userFirstNameColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue().getFirstName()
                )
        );

        userLastNameColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue().getLastName()
                )
        );

        usersTable.setItems(usersModel);
    }


    private void initializeFriendsTable() {

        friendIdColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getId()
                )
        );

        friendFirstNameColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue().getFirstName()
                )
        );

        friendLastNameColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue().getLastName()
                )
        );

        friendsTable.setItems(friendsModel);
    }


    private void initializeRequestsTable() {

        requestIdColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getId()
                )
        );

        requestFromColumn.setCellValueFactory(cell -> {

            Long senderId = cell.getValue().getFrom();

            String senderName = currentUsersModel.stream()
                    .filter(user -> user.getId().equals(senderId))
                    .map(user -> user.getFirstName()
                            + " " + user.getLastName())
                    .findFirst()
                    .orElse("User " + senderId);

            return new ReadOnlyStringWrapper(senderName);
        });

        requestDateColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getDate()
                )
        );

        requestStatusColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getStatus()
                )
        );

        requestsTable.setItems(requestsModel);
    }


    private void initializeCurrentUserComboBox() {

        currentUserComboBox.setItems(currentUsersModel);

        currentUserComboBox.setConverter(
                new StringConverter<User>() {

                    @Override
                    public String toString(User user) {

                        if (user == null) {
                            return "";
                        }

                        return user.getFirstName()
                                + " "
                                + user.getLastName()
                                + " (ID: "
                                + user.getId()
                                + ")";
                    }

                    @Override
                    public User fromString(String string) {
                        return null;
                    }
                }
        );

        currentUserComboBox.valueProperty().addListener(
                (observable, oldUser, newUser) -> {

                    if (userService != null
                            && !refreshingCurrentUsers) {

                        friendsPageNumber = 0;

                        executeAction(() -> {

                            refreshFriends();

                            refreshFriendRequests();
                        });
                    }
                }
        );
    }


    private void initializeButtons() {

        addUserButton.setOnAction(
                event -> handleAddUser()
        );

        editUserButton.setOnAction(
                event -> handleEditUser()
        );

        deleteUserButton.setOnAction(
                event -> handleDeleteUser()
        );

        previousUsersButton.setOnAction(
                event -> handlePreviousUsersPage()
        );

        nextUsersButton.setOnAction(
                event -> handleNextUsersPage()
        );

        previousFriendsButton.setOnAction(
                event -> handlePreviousFriendsPage()
        );

        nextFriendsButton.setOnAction(
                event -> handleNextFriendsPage()
        );

        sendRequestButton.setOnAction(
                event -> handleSendRequest()
        );

        removeFriendButton.setOnAction(
                event -> handleRemoveFriend()
        );

        acceptRequestButton.setOnAction(
                event -> handleAcceptRequest()
        );

        rejectRequestButton.setOnAction(
                event -> handleRejectRequest()
        );

        reportsButton.setOnAction(
                event -> handleOpenReports()
        );
    }


    // =========================
    // REFRESH METHODS
    // =========================

    private void refreshAll() {

        refreshCurrentUsers();

        refreshUsers();

        refreshFriends();

        refreshFriendRequests();
    }


    private void refreshCurrentUsers() {

        User selectedUser = currentUserComboBox.getValue();

        Long selectedId = selectedUser == null
                ? null
                : selectedUser.getId();

        List<User> users = new ArrayList<>();

        userService.getAllUsers().forEach(users::add);

        refreshingCurrentUsers = true;

        try {

            currentUsersModel.setAll(users);

            User updatedSelection = users.stream()
                    .filter(user -> user.getId().equals(selectedId))
                    .findFirst()
                    .orElse(null);

            currentUserComboBox.setValue(updatedSelection);

            if (updatedSelection == null) {
                friendsPageNumber = 0;
            }

        } finally {

            refreshingCurrentUsers = false;
        }
    }


    private void refreshUsers() {

        Page<User> page = userService.getUsersOnPage(
                new Pageable(usersPageNumber, pageSize)
        );

        int totalPages = calculateTotalPages(
                page.getTotalNumberOfElements()
        );

        if (usersPageNumber >= totalPages) {

            usersPageNumber = totalPages - 1;

            page = userService.getUsersOnPage(
                    new Pageable(usersPageNumber, pageSize)
            );
        }

        usersModel.setAll(page.getElementsOnPage());

        usersPageLabel.setText(
                "Page " + (usersPageNumber + 1)
                        + " of " + totalPages
        );

        previousUsersButton.setDisable(
                usersPageNumber == 0
        );

        nextUsersButton.setDisable(
                usersPageNumber >= totalPages - 1
        );
    }


    private void refreshFriends() {

        User currentUser = currentUserComboBox.getValue();

        if (currentUser == null) {

            friendsModel.clear();

            friendsPageLabel.setText("Page 0 of 0");

            previousFriendsButton.setDisable(true);

            nextFriendsButton.setDisable(true);

            return;
        }

        Page<User> page = friendshipService.getFriendsOnPage(
                currentUser.getId(),
                new Pageable(friendsPageNumber, pageSize)
        );

        int totalPages = calculateTotalPages(
                page.getTotalNumberOfElements()
        );

        if (friendsPageNumber >= totalPages) {

            friendsPageNumber = totalPages - 1;

            page = friendshipService.getFriendsOnPage(
                    currentUser.getId(),
                    new Pageable(friendsPageNumber, pageSize)
            );
        }

        friendsModel.setAll(page.getElementsOnPage());

        friendsPageLabel.setText(
                "Page " + (friendsPageNumber + 1)
                        + " of " + totalPages
        );

        previousFriendsButton.setDisable(
                friendsPageNumber == 0
        );

        nextFriendsButton.setDisable(
                friendsPageNumber >= totalPages - 1
        );
    }


    private void refreshFriendRequests() {

        User currentUser = currentUserComboBox.getValue();

        if (currentUser == null) {

            requestsModel.clear();

            return;
        }

        requestsModel.setAll(
                friendRequestService.getReceivedRequests(
                        currentUser.getId()
                )
        );
    }


    private int calculateTotalPages(long totalElements) {

        return Math.max(
                1,
                (int) Math.ceil(
                        (double) totalElements / pageSize
                )
        );
    }


    // =========================
    // PAGINATION HANDLERS
    // =========================

    private void handlePreviousUsersPage() {

        if (usersPageNumber > 0) {

            executeAction(() -> {

                usersPageNumber--;

                refreshUsers();
            });
        }
    }


    private void handleNextUsersPage() {

        executeAction(() -> {

            usersPageNumber++;

            refreshUsers();
        });
    }


    private void handlePreviousFriendsPage() {

        if (friendsPageNumber > 0) {

            executeAction(() -> {

                friendsPageNumber--;

                refreshFriends();
            });
        }
    }


    private void handleNextFriendsPage() {

        executeAction(() -> {

            friendsPageNumber++;

            refreshFriends();
        });
    }


    // =========================
    // USER CRUD
    // =========================

    private void handleAddUser() {

        showEditUserDialog(null);
    }


    private void handleEditUser() {

        User selectedUser = usersTable
                .getSelectionModel()
                .getSelectedItem();

        if (selectedUser == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Please select a user."
            );

            return;
        }

        showEditUserDialog(selectedUser);
    }


    private void handleDeleteUser() {

        User selectedUser = usersTable
                .getSelectionModel()
                .getSelectedItem();

        if (selectedUser == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Please select a user."
            );

            return;
        }

        boolean confirmed = MessageAlert.showConfirmation(
                getOwnerWindow(),
                "Are you sure you want to delete this user?"
        );

        if (confirmed) {

            executeAction(() ->
                    userService.removeUser(selectedUser.getId())
            );
        }
    }


    private void showEditUserDialog(User user) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/views/edit-user-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage dialogStage = new Stage();

            dialogStage.setTitle(
                    user == null ? "Add user" : "Edit user"
            );

            dialogStage.initOwner(getOwnerWindow());

            dialogStage.initModality(Modality.WINDOW_MODAL);

            dialogStage.setScene(new Scene(root));

            dialogStage.setResizable(false);

            EditUserController controller =
                    loader.getController();

            controller.setService(
                    userService,
                    dialogStage,
                    user
            );

            dialogStage.showAndWait();

        } catch (IOException e) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Could not open user dialog: "
                            + e.getMessage()
            );
        }
    }


    // =========================
    // FRIENDSHIPS
    // =========================

    private void handleRemoveFriend() {

        User currentUser = currentUserComboBox.getValue();

        User selectedFriend = friendsTable
                .getSelectionModel()
                .getSelectedItem();

        if (currentUser == null || selectedFriend == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Select the current user and a friend."
            );

            return;
        }

        boolean confirmed = MessageAlert.showConfirmation(
                getOwnerWindow(),
                "Are you sure you want to remove this friend?"
        );

        if (confirmed) {

            executeAction(() ->
                    friendshipService.removeFriendship(
                            currentUser.getId(),
                            selectedFriend.getId()
                    )
            );
        }
    }


    // =========================
    // FRIEND REQUESTS
    // =========================

    private void handleSendRequest() {

        User currentUser = currentUserComboBox.getValue();

        User selectedUser = usersTable
                .getSelectionModel()
                .getSelectedItem();

        if (currentUser == null || selectedUser == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Select the current user and a recipient."
            );

            return;
        }

        executeAction(() -> {

            friendRequestService.sendRequest(
                    currentUser.getId(),
                    selectedUser.getId()
            );

            MessageAlert.showMessage(
                    getOwnerWindow(),
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Friend request sent successfully."
            );
        });
    }


    private void handleAcceptRequest() {

        User currentUser = currentUserComboBox.getValue();

        FriendRequest selectedRequest = requestsTable
                .getSelectionModel()
                .getSelectedItem();

        if (currentUser == null || selectedRequest == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Please select a friend request."
            );

            return;
        }

        executeAction(() ->
                friendRequestService.acceptRequest(
                        selectedRequest.getId(),
                        currentUser.getId()
                )
        );
    }


    private void handleRejectRequest() {

        User currentUser = currentUserComboBox.getValue();

        FriendRequest selectedRequest = requestsTable
                .getSelectionModel()
                .getSelectedItem();

        if (currentUser == null || selectedRequest == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Please select a friend request."
            );

            return;
        }

        executeAction(() ->
                friendRequestService.rejectRequest(
                        selectedRequest.getId(),
                        currentUser.getId()
                )
        );
    }




    // REPORTS
    /**
     * Opens the reports window for the currently
     * selected user.
     */
    private void handleOpenReports() {

        User currentUser = currentUserComboBox.getValue();

        if (currentUser == null) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Please select a current user."
            );

            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/views/reports-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage reportsStage = new Stage();

            reportsStage.setTitle("Social Network Reports");

            reportsStage.initOwner(getOwnerWindow());

            reportsStage.initModality(Modality.WINDOW_MODAL);

            reportsStage.setScene(new Scene(root));

            reportsStage.setMinWidth(850);
            reportsStage.setMinHeight(550);

            ReportController controller =
                    loader.getController();

            controller.setContext(
                    reportService,
                    currentUser
            );

            reportsStage.show();

        } catch (IOException e) {
             e.printStackTrace();

            MessageAlert.showError(
                    getOwnerWindow(),
                    "Could not open reports window: "
                            + e.getMessage()
            );
        }
    }



    // =========================
    // OBSERVER PATTERN
    // =========================

    /**
     * Refreshes the interface when a service
     * publishes a change event.
     *
     * @param event the event describing the change
     */
    @Override
    public void update(ChangeEvent<?> event) {

        executeAction(this::refreshAll);
    }


    /**
     * Unregisters the controller from all services.
     */
    public void dispose() {

        if (userService != null) {
            userService.removeObserver(this);
        }

        if (friendshipService != null) {
            friendshipService.removeObserver(this);
        }

        if (friendRequestService != null) {
            friendRequestService.removeObserver(this);
        }
    }


    // =========================
    // UTILITY METHODS
    // =========================

    private Window getOwnerWindow() {

        return usersTable.getScene().getWindow();
    }


    private void executeAction(Runnable action) {

        try {

            action.run();

        } catch (ValidationException
                 | RepositoryException
                 | IllegalArgumentException
                 | UnsupportedOperationException e) {

            MessageAlert.showError(
                    getOwnerWindow(),
                    e.getMessage()
            );
        }
    }
}