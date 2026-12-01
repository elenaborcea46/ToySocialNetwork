package application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import static javafx.application.Application.launch;

/*
 Represents the entry point of the JavaFX application
 */
public class StartApplication extends Application{

    /**
     * Initializes and displays the primary application window.
     *
     * @param primaryStage the primary stage provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage){

        Label label = new Label("Welcome to ToySocialNetwork!");

        VBox root = new VBox();

        root.getChildren().add(label);

        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("ToySocialNetwork");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args){
        launch(args);
    }
}
