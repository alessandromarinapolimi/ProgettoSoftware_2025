package it.polimi.progettosoftware.client.view.GUI;

import it.polimi.progettosoftware.client.ClientGUI;
import it.polimi.progettosoftware.server.model.Lobby;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;


/**
 * The GUIApplication class extends the JavaFX Application and implements the View interface.
 * It serves as the main entry point for the GUI application, configuring and displaying the initial stage.
 */
public class GUIApplication extends Application {

    protected static ClientGUI client;

    /**
     * Method that configures the given stage with specified parameters.
     *
     * @param stage        the stage to configure
     * @param root         the root node of the scene graph
     * @param minHeight    the minimum height of the stage
     * @param minWidth     the minimum width of the stage
     * @param isFullScreen whether the stage should be full screen
     */
    static void configureStage(@NotNull Stage stage, Parent root, double minHeight, double minWidth, boolean isFullScreen) {
        stage.setScene(new Scene(root));
        stage.setMinHeight(minHeight);
        stage.setMinWidth(minWidth);
        stage.setFullScreen(isFullScreen);
        stage.show();
    }

    /**
     * Sets the client for the GUI application.
     *
     * @param clientParam the client to set
     */
    public static void setClient(ClientGUI clientParam) {
        client = clientParam;
    }

    /**
     * Gets the lobby from the client.
     *
     * @return the lobby
     */
    public static Lobby getLobby() {
        return client.getLobby();
    }

    /**
     * Displays an alert with the specified text on the GUI.
     *
     * @param textAlert the text to display in the alert
     */
    public static void showAlert(String textAlert) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText(textAlert);
            alert.showAndWait();
        });
    }

    public static void main(String[] args) {
        com.sun.javafx.application.PlatformImpl.startup(() -> {
        });
        launch(args);
    }

    /**
     * The main entry point for JavaFX applications.
     *
     * @param stage the primary stage for this application, onto which the application scene can be set.
     */
    @Override
    public void start(@NotNull Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/StartScreen.fxml.fxml"));
            Parent root = loader.load();
            StartScreenController startScreenController = loader.getController();
            client.setStartScreenController(startScreenController);
            client.sendMessages("ASKIFEMPTYLOBBY");
            configureStage(stage, root, 800, 1000, false);
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }
}