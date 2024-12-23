package it.polimi.progettosoftware.client.view.GUI;

import it.polimi.progettosoftware.client.ClientGUI;
import it.polimi.progettosoftware.server.model.Lobby;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;


/**
 * The GUIApplication class extends the JavaFX Application and implements the View interface.
 * It serves as the main entry point for the GUI application, configuring and displaying the initial stage.
 */
public class GUIApplication extends Application {

    protected static ClientGUI client;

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
     * Method that configures the given stage with specified parameters.
     *
     * @param stage         the stage to configure
     * @param root          the root node of the scene graph
     * @param wasFullScreen whether the stage should be full screen
     */
    public static void configureStage(@NotNull Stage stage, Parent root, boolean wasFullScreen) {
        Scene scene = new Scene(root, 1280, 720);
        stage.setScene(scene);
        stage.setFullScreen(wasFullScreen);
        stage.centerOnScreen();
        GUIController.stage = stage;
        stage.show();
    }

    /**
     * The main entry point for JavaFX applications.
     *
     * @param stage the primary stage for this application, onto which the application scene can be set.
     */
    @Override
    public void start(@NotNull Stage stage) {
        GUIController.changeScene("/fxml/StartScreen.fxml", stage);
        client.sendMessages("ASKIFEMPTYLOBBY");
    }
}