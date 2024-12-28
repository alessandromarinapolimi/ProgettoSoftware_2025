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
    private Button startNewGameButton;
    @FXML
    private Button startLoadGameButton;
    private String mode;

    @Override
    protected void initializeScreen() {
        Lobby lobby = client.getLobby();
        this.mode = lobby.getMode();
        updateLobbyView(lobby);
    }

    /**
     * Updates the waiting room based on the number of players in the lobby.
     * Shows the player's username, and marks the current user with "(You)".
     */
    public void updateLobbyView(Lobby lobby) {
        Platform.runLater(() -> {
            updatePlayerList(lobby);
            boolean isMaster = client.getPlayer().isMaster() || client.getPlayer().getUsername().equals(client.getLobby().getPlayers().get(0).getUsername());
            boolean hasNotEnoughPlayers = lobby.getPLayersNumber() < 2;
            updateStartGameButton(startNewGameButton, "new", isMaster, hasNotEnoughPlayers);
            updateStartGameButton(startLoadGameButton, "load", isMaster, hasNotEnoughPlayers);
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

    @Override
    @FXML
    void switchToMainMenu() {
        GUIController.changeScene("/fxml/StartScreen.fxml");
        if (client.getLobby().getMode().equals("new")) {
            if (client.getLobby().getPLayersNumber() > 1)
                client.sendMessages("REMOVEPLAYERFROMLOBBY");
            else if (client.getLobby().getPLayersNumber() == 1)
                client.sendMessages("DELETELOBBY");
        } else {
            client.sendMessages("LOADQUIT");
        }
    }

    @FXML
    private void onQuitClicked() {
        Platform.exit();
        if (client.getLobby() != null) {
            if (client.getLobby().getMode().equals("new")) {
                if (client.getLobby().getPLayersNumber() > 1)
                    client.sendMessages("REMOVEPLAYERFROMLOBBY");
                else if (client.getLobby().getPLayersNumber() == 1)
                    client.sendMessages("DELETELOBBY");
            } else {
                client.sendMessages("LOADQUIT");
            }
        }
        client.sendMessages("QUIT");
    }

    private void updateStartGameButton(Button startButton, String mode, boolean isMaster, boolean hasEnoughPlayers) {
        if (startButton == null || !this.mode.equals(mode)) return;
        startButton.setVisible(isMaster);
        startButton.setManaged(isMaster);
        startButton.setDisable(hasEnoughPlayers);
    }


    /**
     * Sends a message to the server indicating that the client is ready to start the game.
     */
    public void onStartNewGame() {
        client.sendMessages("STARTNEWGAME");
    }

    public void onStartLoadGame() {
        client.sendMessages("STARTLOADGAME");
    }

    public void onKeyPressed(@NotNull KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER && client.getPlayer().isMaster() && client.getLobby().getPLayersNumber() == 2) {
            if (mode.equals("load")) onStartLoadGame();
            else onStartNewGame();
            event.consume();
            return;
        }

        if (event.getCode() == KeyCode.BACK_SPACE) {
            switchToMainMenu();
            event.consume();
            return;
        }

        event.consume();
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}