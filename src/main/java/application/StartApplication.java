package application;

import controller.MainController;
import controller.MessageAlert;

import domain.User;
import domain.Friendship;
import domain.FriendRequest;

import exceptions.ValidationException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import repository.UserDatabaseRepository;
import repository.FriendshipDatabaseRepository;
import repository.FriendRequestDatabaseRepository;

import service.UserService;
import service.FriendshipService;
import service.FriendRequestService;
import service.ReportService;

import validation.Validator;
import validation.UserValidator;
import validation.FriendshipValidator;
import validation.FriendRequestValidator;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Entry point of the JavaFX social network application.
 *
 * Initializes configuration, repositories, services
 * and the main graphical interface.
 */
public class StartApplication extends Application {

    private MainController mainController;

    /**
     * Initializes and displays the main application window.
     *
     * @param primaryStage the primary JavaFX stage
     */
    @Override
    public void start(Stage primaryStage) {

        try {

            // 1. Load configuration

            Properties properties = loadProperties();

            String url = getRequiredProperty(
                    properties, "db.url"
            );

            String user = getRequiredProperty(
                    properties, "db.user"
            );

            String password = getRequiredProperty(
                    properties, "db.password"
            );

            int pageSize = Integer.parseInt(
                    properties.getProperty("db.pageSize", "5")
            );


            // 2. Initialize validators

            Validator<User> userValidator = new UserValidator();

            Validator<User> combinedUserValidator = entity -> {

                userValidator.validate(entity);

                if (entity.getFirstName().length() > 10
                        || entity.getLastName().length() > 10) {

                    throw new ValidationException(
                            "Names must contain at most 10 characters."
                    );
                }
            };

            Validator<Friendship> friendshipValidator =
                    new FriendshipValidator();

            Validator<FriendRequest> friendRequestValidator =
                    new FriendRequestValidator();


            // 3. Initialize repositories

            UserDatabaseRepository userRepository =
                    new UserDatabaseRepository(
                            combinedUserValidator,
                            url,
                            user,
                            password
                    );

            FriendshipDatabaseRepository friendshipRepository =
                    new FriendshipDatabaseRepository(
                            friendshipValidator,
                            url,
                            user,
                            password
                    );

            FriendRequestDatabaseRepository friendRequestRepository =
                    new FriendRequestDatabaseRepository(
                            url,
                            user,
                            password,
                            friendRequestValidator
                    );


            // 4. Initialize services

            UserService userService = new UserService(
                    userRepository,
                    friendshipRepository,
                    true
            );

            FriendshipService friendshipService =
                    new FriendshipService(
                            friendshipRepository,
                            userRepository
                    );

            FriendRequestService friendRequestService =
                    new FriendRequestService(
                            userRepository,
                            friendshipRepository,
                            friendRequestRepository
                    );

            ReportService reportService = new ReportService(
                    userRepository,
                    friendshipRepository,
                    friendRequestRepository
            );


            // 5. Load the main FXML view

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/views/main_view.fxml"
                    )
            );

            Parent root = loader.load();


            // 6. Obtain the controller

            mainController = loader.getController();


            // 7. Configure the primary stage

            Scene scene = new Scene(root);

            primaryStage.setTitle("ToySocialNetwork");

            primaryStage.setScene(scene);

            primaryStage.setMinWidth(900);

            primaryStage.setMinHeight(650);


            // 8. Inject services into the controller

            mainController.setServices(
                    userService,
                    friendshipService,
                    friendRequestService,
                    reportService,
                    pageSize
            );


            // 9. Display the graphical interface

            primaryStage.show();

        } catch (Exception e) {

            e.printStackTrace();

            MessageAlert.showError(
                    null,
                    "Application initialization failed: "
                            + e.getMessage()
            );

            javafx.application.Platform.exit();
        }
    }


    /**
     * Loads the application configuration file.
     *
     * @return the application properties
     * @throws IOException if the file cannot be loaded
     */
    private Properties loadProperties() throws IOException {

        Properties properties = new Properties();

        try (InputStream input =
                     StartApplication.class
                             .getClassLoader()
                             .getResourceAsStream(
                                     "config.properties"
                             )) {

            if (input == null) {

                throw new IOException(
                        "config.properties was not found."
                );
            }

            properties.load(input);
        }

        return properties;
    }


    /**
     * Retrieves a required configuration property.
     *
     * @param properties the application properties
     * @param key the property name
     * @return the property value
     */
    private String getRequiredProperty(
            Properties properties,
            String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Missing configuration property: " + key
            );
        }

        return value;
    }


    /**
     * Releases controller subscriptions when
     * the application is closed.
     */
    @Override
    public void stop() {

        if (mainController != null) {

            mainController.dispose();
        }
    }


    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        launch(args);
    }
}