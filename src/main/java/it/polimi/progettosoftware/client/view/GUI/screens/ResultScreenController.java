package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.GUIResourceManager;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;

public class ResultScreenController extends GUIController {
    @FXML
    private StackPane root;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private ListView<String> resultListView;
    @FXML
    private Button mainMenuButton;
    @FXML
    private Button quitButton;

    @FXML
    public void initialize() {
        backgroundImage.setImage(GUIResourceManager.getInstance().getBoardImage());
        resizeManager(root, backgroundImage);
    }

    public void showResults(@NotNull List<User> players) {
        Platform.runLater(() -> {
            resultListView.getItems().clear();

            // Add winner with trophy emoji
            String winnerText = "🏆 Winner: " + players.get(0).getUsername();
            resultListView.getItems().add(winnerText);

            // Add loser
            String loserText = "Runner-up: " + players.get(1).getUsername();
            resultListView.getItems().add(loserText);

            // Disable buttons interaction after showing results
            disableInteraction();
        });
    }

    private void disableInteraction() {
        resultListView.setMouseTransparent(true);
        resultListView.setFocusTraversable(false);
    }

    @FXML
    public void switchToMainMenu() throws IOException {
        GUIController.changeScene("/fxml/StartScreen.fxml");

        if (client.getLobby().getNumOfPlayers() > 0)
            client.sendMessages("REMOVEPLAYERFROMLOBBY");
    }

    @FXML
    private void onQuitClicked() {
        Platform.exit();
    }

    public void onKeyPressed(@NotNull KeyEvent event) throws IOException {
        if (event.getCode() == KeyCode.ESCAPE) {
            switchToMainMenu();
            event.consume();
            return;
        }

        event.consume();
    }
}