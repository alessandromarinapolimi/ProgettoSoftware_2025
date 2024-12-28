package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.GUIResourceManager;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicBoolean;

public abstract class BaseScreenController extends GUIController {
    @FXML
    protected StackPane root;
    @FXML
    protected ImageView backgroundImage;
    @FXML
    private Button quitButton;

    @FXML
    public void initialize() {
        backgroundImage.setImage(GUIResourceManager.getInstance().getBoardImage());
        Platform.runLater(() -> {
            resizeManager(root, backgroundImage);
            root.getScene().getWindow().addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, this::handleWindowCloseRequest);
        });
        initializeScreen();
    }

    protected void resizeManager(@NotNull Node root, ImageView backgroundImage) {
        Scene scene = root.getScene();
        if (scene == null) return;
        Stage stage = (Stage) scene.getWindow();
        if (stage == null) return;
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

    private void handleWindowCloseRequest(@NotNull WindowEvent windowEvent) {
        windowEvent.consume();
        onQuitClicked();
    }


    @FXML
    private void onQuitClicked() {
        Platform.exit();
        if (client.getLobby() != null) {
            if (client.getLobby().getPLayersNumber() > 1)
                client.sendMessages("REMOVEPLAYERFROMLOBBY");
            else if (client.getLobby().getPLayersNumber() == 1)
                client.sendMessages("DELETELOBBY");
        }
        client.sendMessages("QUIT");
    }

    @FXML
    void switchToMainMenu() {
        GUIController.changeScene("/fxml/StartScreen.fxml");

        if (client.getLobby().getPLayersNumber() > 1)
            client.sendMessages("REMOVEPLAYERFROMLOBBY");
        else if (client.getLobby().getPLayersNumber() == 1)
            client.sendMessages("DELETELOBBY");
    }

    // Template method to be implemented by concrete controllers
    protected abstract void initializeScreen();
}