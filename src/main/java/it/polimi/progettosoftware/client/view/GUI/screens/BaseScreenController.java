package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.GUIResourceManager;
import it.polimi.progettosoftware.server.model.Message;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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
    protected Button quitButton;
    @FXML
    protected TextField messageInput;
    @FXML
    protected ListView<String> chatListView;

    public void sendMessage(@NotNull Message message) {
        String from = client.getLobby().getPlayers().get(message.getFrom()).getUsername();
        Platform.runLater(() -> chatListView.getItems().add(from + (message.getFrom() == client.getPlayer().getId() ? " (You): " : ": ") + message.getMessage()));
    }

    @FXML
    public void initialize() {
        backgroundImage.setImage(GUIResourceManager.getInstance().getBoardImage());
        Platform.runLater(() -> {
            resizeManager(root, backgroundImage);
            Scene scene = root.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        handleEscapeKey();
                        event.consume();
                    }
                });
                if (scene.getWindow() != null) {
                    scene.getWindow().addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, this::handleWindowCloseRequest);
                }
            }
        });
        initializeScreen();
    }

    @FXML
    protected void onSendMessage() {
        String messageBody = messageInput.getText().trim();
        if (!messageBody.isEmpty()) {
            Message message = new Message(messageBody, client.getPlayer().getId());
            client.sendMessages("CHAT", message);
            messageInput.clear();
        }
    }

    protected void resizeManager(@NotNull Node root, ImageView backgroundImage) {
        Scene scene = root.getScene();
        if (scene == null) return;
        Stage stage = (Stage) scene.getWindow();
        if (stage == null) return;
        // Set initial minimum dimensions
        stage.setMinHeight(690);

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
    void onQuitClicked() {
        Platform.exit();
        if (client.getLobby() != null) client.sendMessages("REMOVEPLAYERFROMLOBBY");
        client.sendMessages("QUIT");

        client.setPlayer(new User());
    }

    protected void handleEscapeKey() {
    }

    @FXML
    void switchToMainMenu() {
        GUIController.changeScene("/fxml/StartScreen.fxml");
        client.sendMessages("REMOVEPLAYERFROMLOBBY");

        client.setPlayer(new User());
    }

    // Template method to be implemented by concrete controllers
    protected abstract void initializeScreen();
}