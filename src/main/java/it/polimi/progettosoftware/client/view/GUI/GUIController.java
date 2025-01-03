package it.polimi.progettosoftware.client.view.GUI;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;


/**
 * General controller class for the different screens.
 * Extends {@link GUIApplication}, which provides basic functionality for game-related views.
 */
public class GUIController extends GUIApplication {

    @FXML
    public static Stage stage;

    /**
     * Changes the current scene to a new scene specified by the FXML file name.
     *
     * @param fxmlFileName the name of the FXML file to load
     */
    public static void changeScene(String fxmlFileName) {
        Platform.runLater(() -> {
            try {

                URL fxmlUrl = GUIApplication.class.getResource(fxmlFileName);
                if (fxmlFileName.endsWith("/fxml/StartScreen.fxml")) {
                    client.setPlayer(null);
                    client.setLobby(null);
                }
                if (fxmlUrl == null) throw new FileNotFoundException("FXML file not found: " + fxmlFileName);

                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent root = loader.load();

                client.setScreenController(loader.getController());
                GUIApplication.configureStage(GUIController.stage, root, GUIController.stage.isFullScreen() && GUIController.stage.isFullScreen());

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @FXML
    public void initialize() {
        stage = new Stage();
        client.setStage(stage);
    }
}