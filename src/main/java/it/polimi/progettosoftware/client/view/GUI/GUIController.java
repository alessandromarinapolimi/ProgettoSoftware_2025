package it.polimi.progettosoftware.client.view.GUI;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.jetbrains.annotations.NotNull;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;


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

    /**
     * Method that exits the game when triggered the button "Exit".
     *
     * @param actionEvent the action event that triggered the exit
     */
    public void exitGame(@NotNull ActionEvent actionEvent) {
        handleExitGame(actionEvent, null);
    }


    /**
     * Method that exits the game when triggered the window button [X].
     *
     * @param windowEvent the window event that triggered the exit
     */
    public void exitGame(WindowEvent windowEvent) {
        handleExitGame(null, windowEvent);
    }


    /**
     * Method that handles the exit game process, showing a confirmation dialog.
     *
     * @param actionEvent the action event that triggered the exit
     * @param windowEvent the window event that triggered the exit
     */
    public void handleExitGame(ActionEvent actionEvent, WindowEvent windowEvent) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setHeaderText("EXIT");
        alert.setTitle("Exit Game");
        alert.setContentText("Are you sure you want to exit the game?");

        ButtonType buttonTypeOK = new ButtonType("Yes");

        alert.getButtonTypes().setAll(buttonTypeOK);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == buttonTypeOK) {
            client.sendMessages("CLOSE");
            client.setDisconnection(true);
            if (actionEvent != null) {
                stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            } else {
                stage = (Stage) windowEvent.getSource();
            }
            stage.close();
            System.exit(0);
        } else {
            if (windowEvent != null) {
                windowEvent.consume();
            }
        }
    }
}