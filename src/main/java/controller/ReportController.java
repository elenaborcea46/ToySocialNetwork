
package controller;

import domain.User;
import domain.FriendRequestStatus;
import domain.reports.*;
import service.ReportService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller responsible for generating and displaying
 * social network reports.
 */
public class ReportController {

    // HEADER

    @FXML
    private Label currentUserLabel;


    // R1 - HISTORY

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private TableView<HistoryEntry> historyTable;

    @FXML
    private TableColumn<HistoryEntry, LocalDateTime> historyDateColumn;

    @FXML
    private TableColumn<HistoryEntry, ActivityType> historyActivityColumn;

    @FXML
    private TableColumn<HistoryEntry, String> historyUserColumn;

    @FXML
    private TableColumn<HistoryEntry, FriendRequestStatus> historyStatusColumn;


    // R2 - TOP USERS

    @FXML
    private Spinner<Integer> topNSpinner;

    @FXML
    private TableView<UserStat> topUsersTable;

    @FXML
    private TableColumn<UserStat, String> topFirstNameColumn;

    @FXML
    private TableColumn<UserStat, String> topLastNameColumn;

    @FXML
    private TableColumn<UserStat, Long> topFriendsColumn;


    // R3 - FRIEND SUGGESTIONS

    @FXML
    private TableView<FriendSuggestion> suggestionsTable;

    @FXML
    private TableColumn<FriendSuggestion, String> suggestionFirstNameColumn;

    @FXML
    private TableColumn<FriendSuggestion, String> suggestionLastNameColumn;

    @FXML
    private TableColumn<FriendSuggestion, Long> mutualFriendsColumn;


    // R4 - STATISTICS

    @FXML
    private PieChart requestStatusChart;

    @FXML
    private BarChart<String, Number> friendshipChart;


    // DEPENDENCIES

    private ReportService reportService;

    private User currentUser;


    // TABLE MODELS

    private final ObservableList<HistoryEntry> historyModel =
            FXCollections.observableArrayList();

    private final ObservableList<UserStat> topUsersModel =
            FXCollections.observableArrayList();

    private final ObservableList<FriendSuggestion> suggestionsModel =
            FXCollections.observableArrayList();


    /**
     * Initializes the graphical components after FXML loading.
     */
    @FXML
    private void initialize() {

        initializeHistoryTable();
        initializeTopUsersTable();
        initializeSuggestionsTable();

        topNSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(
                        1, 100, 5
                )
        );

        requestStatusChart.setAnimated(false);
        friendshipChart.setAnimated(false);
    }


    /**
     * Injects the report service and the current user.
     *
     * @param reportService the report service
     * @param currentUser the selected user
     */
    public void setContext(ReportService reportService,
                           User currentUser) {

        this.reportService = reportService;
        this.currentUser = currentUser;

        currentUserLabel.setText(
                "Current user: "
                        + currentUser.getFirstName()
                        + " "
                        + currentUser.getLastName()
        );
    }


    /**
     * Configures the history table columns and its model.
     */
    private void initializeHistoryTable() {

        historyDateColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().date()
                )
        );

        historyActivityColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().activityType()
                )
        );

        historyUserColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().user().getFirstName()
                                + " "
                                + cellData.getValue().user().getLastName()
                )
        );

        historyStatusColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().status()
                )
        );

        historyTable.setItems(historyModel);
    }


    /**
     * Configures the top users table columns and its model.
     */
    private void initializeTopUsersTable() {

        topFirstNameColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().user().getFirstName()
                )
        );

        topLastNameColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().user().getLastName()
                )
        );

        topFriendsColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().numberOfFriends()
                )
        );

        topUsersTable.setItems(topUsersModel);
    }


    /**
     * Configures the friend suggestions table and its model.
     */
    private void initializeSuggestionsTable() {

        suggestionFirstNameColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().user().getFirstName()
                )
        );

        suggestionLastNameColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().user().getLastName()
                )
        );

        mutualFriendsColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().numberOfMutualFriends()
                )
        );

        suggestionsTable.setItems(suggestionsModel);
    }


    /**
     * Generates the chronological history report.
     */
    @FXML
    private void handleGenerateHistory() {

        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();

        historyModel.clear();

        if (from == null || to == null) {
            showMessage("Please select both dates.");
            return;
        }

        if (from.isAfter(to)) {
            showMessage("The start date cannot be after the end date.");
            return;
        }

        try {

            List<HistoryEntry> history =
                    reportService.getHistory(
                            currentUser.getId(),
                            from,
                            to
                    );

            historyModel.setAll(history);

            if (history.isEmpty()) {
                showMessage("No activity found for the selected period.");
            }

        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }


    /**
     * Generates the ranking of users by number of friends.
     */
    @FXML
    private void handleGenerateRanking() {

        topUsersModel.clear();

        try {

            int n = topNSpinner.getValue();

            List<UserStat> ranking =
                    reportService.getTopUsers(n);

            topUsersModel.setAll(ranking);

            if (ranking.isEmpty()) {
                showMessage("No users found.");
            }

        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }


    /**
     * Generates friendship suggestions for the current user.
     */
    @FXML
    private void handleGenerateSuggestions() {

        suggestionsModel.clear();

        try {

            List<FriendSuggestion> suggestions =
                    reportService.getFriendSuggestions(
                            currentUser.getId()
                    );

            suggestionsModel.setAll(suggestions);

            if (suggestions.isEmpty()) {
                showMessage("No friendship suggestions found.");
            }

        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }


    /**
     * Generates and displays the statistical report.
     */
    @FXML
    private void handleGenerateStatistics() {

        requestStatusChart.getData().clear();
        friendshipChart.getData().clear();

        try {

            StatisticsReport statistics =
                    reportService.getStatistics(
                            currentUser.getId()
                    );

            boolean hasRequests = statistics.requestStats()
                    .stream()
                    .anyMatch(stat -> stat.numberOfRequests() > 0);

            boolean hasFriendships = statistics.friendshipStats()
                    .stream()
                    .anyMatch(stat -> stat.numberOfFriendships() > 0);

            if (!hasRequests && !hasFriendships) {
                showMessage("No statistics available for the current user.");
                return;
            }

            populateRequestStatusChart(statistics.requestStats());

            populateFriendshipChart(statistics.friendshipStats());

        } catch (RuntimeException e) {
            showMessage(e.getMessage());
        }
    }


    /**
     * Displays the number of friend requests by status.
     *
     * @param statistics the request status statistics
     */
    private void populateRequestStatusChart(
            List<RequestStatusStat> statistics) {

        ObservableList<PieChart.Data> chartData =
                statistics.stream()
                        .filter(stat -> stat.numberOfRequests() > 0)
                        .map(stat -> new PieChart.Data(
                                stat.status().name(),
                                stat.numberOfRequests()
                        ))
                        .collect(Collectors.toCollection(
                                FXCollections::observableArrayList
                        ));

        requestStatusChart.setData(chartData);
    }


    /**
     * Displays the number of new friendships by month.
     *
     * @param statistics the monthly friendship statistics
     */
    private void populateFriendshipChart(
            List<MonthlyFriendshipStat> statistics) {

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("New friendships");

        ObservableList<XYChart.Data<String, Number>> chartData =
                statistics.stream()
                        .map(stat ->
                                new XYChart.Data<String, Number>(
                                        stat.month().toString(),
                                        stat.numberOfFriendships()
                                )
                        )
                        .collect(Collectors.toCollection(
                                FXCollections::observableArrayList
                        ));

        series.setData(chartData);

        friendshipChart.getData().setAll(List.of(series));
    }


    /**
     * Displays a message using the application's alert utility.
     *
     * @param message the message to display
     */
    private void showMessage(String message) {

        MessageAlert.showError(
                currentUserLabel.getScene().getWindow(),
                message
        );
    }
}
