package controller;

import domain.User;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserService;

/**
 * Controller responsible for adding and editing users.
 */
public class EditUserController {

    @FXML
    private Label titleLabel;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private UserService userService;

    private Stage dialogStage;

    private User user;

    /**
     * Initializes the controller after loading the FXML.
     */
    @FXML
    private void initialize() {

        saveButton.setOnAction(event -> handleSave());

        cancelButton.setOnAction(event -> handleCancel());
    }

    /**
     * Configures the dialog for adding or editing a user.
     *
     * @param userService the user service
     * @param dialogStage the dialog window
     * @param user the user to edit, or null for a new user
     */
    public void setService(
            UserService userService,
            Stage dialogStage,
            User user) {

        this.userService = userService;
        this.dialogStage = dialogStage;
        this.user = user;

        if (user == null) {

            titleLabel.setText("Add user");

            firstNameField.clear();
            lastNameField.clear();

        } else {

            titleLabel.setText("Edit user");

            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
        }
    }

    /**
     * Saves the user information.
     */
    @FXML
    private void handleSave() {

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        try {

            if (user == null) {

                userService.addUser(firstName, lastName);

            } else {

                userService.updateUser(
                        user.getId(),
                        firstName,
                        lastName
                );
            }

            dialogStage.close();

        } catch (ValidationException | RepositoryException e) {

            MessageAlert.showError(
                    dialogStage,
                    e.getMessage()
            );
        }
    }

    /**
     * Closes the dialog without saving changes.
     */
    @FXML
    private void handleCancel() {

        dialogStage.close();
    }
}