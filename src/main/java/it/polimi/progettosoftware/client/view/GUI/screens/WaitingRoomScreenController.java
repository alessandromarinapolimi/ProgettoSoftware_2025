package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jetbrains.annotations.NotNull;

public class WaitingRoomScreenController extends BaseScreenController {
    @FXML
    private Label lobbyCodeLabel;
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button startGameButton;

    @Override
    protected void initializeScreen() {
        updateLobbyView(client.getLobby());
    }

    /**
     * Updates the waiting room based on the number of players in the lobby.
     * Shows the player's username, and marks the current user with "(You)".
     */
    public void updateLobbyView(Lobby lobby) {
        Platform.runLater(() -> {
            updatePlayerList(lobby);
            updateStartGameButton(lobby);
            updateCode(lobby.getCode());
        });
    }

    private void updateCode(String code) {
        if (lobbyCodeLabel != null)
            lobbyCodeLabel.setText("Lobby code: " + code);
    }

    private void updatePlayerList(Lobby lobby) {
        if (playerListView == null) return;

        playerListView.getItems().clear();
        String currentUsername = client.getPlayer().getUsername();

        for (User player : lobby.getPlayers()) {
            String displayName = player.getUsername();
            if (displayName.equals(currentUsername)) {
                displayName += " (You)";
            }
            playerListView.getItems().add(displayName);
        }
    }

    private void updateStartGameButton(Lobby lobby) {
        if (startGameButton == null) return;

        boolean isMaster = client.getPlayer().isMaster();
        boolean hasEnoughPlayers = lobby.getPLayersNumber() >= 2;

        startGameButton.setVisible(isMaster);
        startGameButton.setManaged(isMaster);
        startGameButton.setDisable(!hasEnoughPlayers);
    }

    /**
     * Method triggered when "< Back" button is clicked
     * Switches back to the previous screen from present screen.
     */
    public void switchBackToStartScreen() {
        GUIController.changeScene("/fxml/StartScreen.fxml");

        if (client.getLobby().getPLayersNumber() > 1)
            client.sendMessages("REMOVEPLAYERFROMLOBBY");
        else if (client.getLobby().getPLayersNumber() == 1)
            client.sendMessages("DELETELOBBY");
    }

    /**
     * Sends a message to the server indicating that the client is ready to start the game.
     */
    public void onStartGame() {
        client.sendMessages("STARTGAME");
    }

    public void onKeyPressed(@NotNull KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER && client.getPlayer().isMaster() && client.getLobby().getPLayersNumber() == 2) {
            onStartGame();
            event.consume();
            return;
        }

        if (event.getCode() == KeyCode.BACK_SPACE) {
            switchBackToStartScreen();
            event.consume();
            return;
        }

        event.consume();
    }
}