package it.polimi.progettosoftware.client.view.GUI;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.jetbrains.annotations.NotNull;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * General controller class for the different screens.
 * Extends {@link GUIApplication}, which provides basic functionality for game-related views.
 */
@SuppressWarnings("SpellCheckingInspection")
public class GUIController extends GUIApplication {

    @FXML
    public static Stage stage;
    @FXML
    public AnchorPane anchorPane;
    @FXML
    public ImageView imageView;
    @FXML
    public ImageView fullScreenButton;
    @FXML
    public Button backButton;
    @FXML
    public Button scorePlateauButton;
    @FXML
    public TextField usernameField;
    public boolean isFullScreen = false;

    /**
     * Changes the current scene to a new scene specified by the FXML file name.
     *
     * @param fxmlFileName the name of the FXML file to load
     * @param newStage     the stage on which to set the new scene
     */
    public static void changeScene(String fxmlFileName, Stage newStage) {
        Platform.runLater(() -> {
            try {
                URL fxmlUrl = GUIApplication.class.getResource(fxmlFileName);
                if (fxmlUrl == null) throw new FileNotFoundException("FXML file not found: " + fxmlFileName);

                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent root = loader.load();

                boolean isFullScreenBefore = newStage != null && newStage.isFullScreen();
                Scene scene = new Scene(root);

                if (newStage != null) {
                    newStage.setScene(scene);
                    newStage.setFullScreen(isFullScreenBefore);
                    newStage.setMinWidth(1280);
                    newStage.setMinHeight(720);
                    newStage.show();
                }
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

    protected void resizeManager(Node root, ImageView backgroundImage) {
        Platform.runLater(() -> {
            Scene scene = root.getScene();
            if (scene != null) {
                Stage stage = (Stage) scene.getWindow();
                if (stage != null) {
                    // Set initial minimum dimensions
                    stage.setMinWidth(640);
                    stage.setMinHeight(360);

                    // Configure background image
                    backgroundImage.setPreserveRatio(true);

                    // Use AtomicBoolean to prevent recursive calls
                    AtomicBoolean isAdjusting = new AtomicBoolean(false);

                    // Single listener for both width and height
                    ChangeListener<Number> dimensionListener = (obs, oldVal, newVal) -> {
                        if (!isAdjusting.get()) {
                            isAdjusting.set(true);

                            double width = stage.getWidth();
                            double height = stage.getHeight();
                            double aspectRatio = 16.0 / 9.0;

                            // Calcola le dimensioni target basate su quale proprietà è cambiata
                            if (obs == stage.widthProperty()) {
                                double targetHeight = width / aspectRatio;
                                // Usa una soglia per evitare micro-aggiustamenti
                                if (Math.abs(height - targetHeight) > 1) {
                                    stage.setHeight(targetHeight);
                                }
                            } else {
                                double targetWidth = height * aspectRatio;
                                if (Math.abs(width - targetWidth) > 1) {
                                    stage.setWidth(targetWidth);
                                }
                            }

                            // Aggiorna le dimensioni dell'immagine di sfondo
                            double sceneWidth = scene.getWidth();
                            double sceneHeight = scene.getHeight();

                            if (sceneWidth / sceneHeight > aspectRatio) {
                                backgroundImage.setFitWidth(sceneWidth);
                                backgroundImage.setFitHeight(sceneWidth / aspectRatio);
                            } else {
                                backgroundImage.setFitHeight(sceneHeight);
                                backgroundImage.setFitWidth(sceneHeight * aspectRatio);
                            }

                            isAdjusting.set(false);
                        }
                    };

                    // Aggiungi i listener una sola volta
                    stage.widthProperty().addListener(dimensionListener);
                    stage.heightProperty().addListener(dimensionListener);
                }
            }
        });
    }

    /**
     * Toggles the full-screen mode of the application.
     */
    @FXML
    public void toggleFullScreen() {
        Stage stage = (Stage) fullScreenButton.getScene().getWindow();

        if (!(stage.isFullScreen())) {
            stage.setFullScreen(true);
            isFullScreen = true;
        } else {
            stage.setFullScreen(false);
            isFullScreen = false;
        }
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
            client.sendMessages("STOPEXECUTIONREQUEST");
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