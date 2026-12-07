package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Utility class for displaying JavaFX alert dialogs.
 */
public final class MessageAlert {

    private MessageAlert() {
    }

    /**
     * Displays a message dialog.
     *
     * @param owner the owner window
     * @param type the alert type
     * @param title the dialog title
     * @param message the displayed message
     */
    public static void showMessage(
            Window owner,
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        if (owner != null) {
            alert.initOwner(owner);
        }

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    /**
     * Displays an error message.
     *
     * @param owner the owner window
     * @param message the error message
     */
    public static void showError(
            Window owner,
            String message) {

        showMessage(
                owner,
                Alert.AlertType.ERROR,
                "Error",
                message
        );
    }

    /**
     * Displays a confirmation dialog.
     *
     * @param owner the owner window
     * @param message the confirmation message
     * @return true if the user confirms the action
     */
    public static boolean showConfirmation(
            Window owner,
            String message) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        if (owner != null) {
            alert.initOwner(owner);
        }

        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText(message);

        return alert.showAndWait()
                .filter(ButtonType.OK::equals)
                .isPresent();
    }
}
