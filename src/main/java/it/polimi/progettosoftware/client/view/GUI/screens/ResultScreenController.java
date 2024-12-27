package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ResultScreenController extends BaseScreenController {
    @FXML
    private Button rematchButton;
    @FXML
    private ListView<String> resultListView;
    @FXML
    private Button mainMenuButton;
    @FXML
    private Button quitButton;

    @Override
    protected void initializeScreen() {
        rematchButton.setDisable(false);
        showResults(client.getLobby().getRanking());
        showConfetti();
    }

    public void showConfetti() {
        // todo Confetti animation logic
    }

    public void showResults(@NotNull List<User> players) {
        Platform.runLater(() -> {
            resultListView.getItems().clear();

            // Add winner with trophy emoji
            String winnerText = "🏆 Winner: " + players.get(0).getUsername() + (players.get(0).getUsername().equals(client.getPlayer().getUsername()) ? " (You)" : "");
            resultListView.getItems().add(winnerText);

            // Add loser
            String loserText = "Runner-up: " + players.get(1).getUsername() + (players.get(1).getUsername().equals(client.getPlayer().getUsername()) ? " (You)" : "");
            resultListView.getItems().add(loserText);
        });
    }

    @FXML
    private void switchToMainMenu() {
        GUIController.changeScene("/fxml/StartScreen.fxml");

        if (client.getLobby().getPLayersNumber() > 1)
            client.sendMessages("REMOVEPLAYERFROMLOBBY");
        else if (client.getLobby().getPLayersNumber() == 1)
            client.sendMessages("DELETELOBBY");
    }

    @FXML
    private void onQuitClicked() {
        Platform.exit();

        if (client.getLobby().getPLayersNumber() > 1)
            client.sendMessages("REMOVEPLAYERFROMLOBBY");
        else if (client.getLobby().getPLayersNumber() == 1)
            client.sendMessages("DELETELOBBY");

    }

    public void onKeyPressed(@NotNull KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            switchToMainMenu();
            event.consume();
            return;
        }

        event.consume();
    }

    @FXML
    private void onRematchedClicked() {
        rematchButton.setDisable(true);
        client.sendMessages("REMATCHLOBBY");
    }
}