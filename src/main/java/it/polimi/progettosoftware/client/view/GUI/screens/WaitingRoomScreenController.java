package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.ResourceManager;
import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

public class WaitingRoomScreenController extends GUIController {
    @FXML
    private Label lobbyCodeLabel;
    @FXML
    private StackPane root;
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button startGameButton;
    @FXML
    private ImageView backgroundImage;

    public ListView<String> getPlayerListView() {
        return playerListView;
    }

    public Button getStartGameButton() {
        return startGameButton;
    }

    @FXML
    public void initialize() {
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        resizeManager(root, backgroundImage);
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
        boolean hasEnoughPlayers = lobby.getNumOfPlayers() >= 2;

        startGameButton.setVisible(isMaster);
        startGameButton.setManaged(isMaster);
        startGameButton.setDisable(!hasEnoughPlayers);
    }

    /**
     * Method triggered when "< Back" button is clicked
     * Switches back to the previous screen from present screen.
     *
     * @param event the event that triggers this method is the button "< Back"
     * @throws IOException if an I/O exception occurs while loading the StartScreen.fxml file
     */
    public void switchBackToStartScreen(@NotNull Event event) throws IOException {
        GUIController.changeScene("/fxml/StartScreen.fxml");

        //   client.sendMessages("REMOVEPLAYERFROMLOBBY");

        if (client.getLobby().getPlayers().size() == 1)
            client.sendMessages("DELETELOBBY", client.getLobby().getCode());
// todo delete lobby se lobby grande 1 giocatore

    }

    /**
     * Sends a message to the server indicating that the client is ready to start the game.
     */
    public void onStartGame(Event event) {
        client.sendMessages("READYTOPLAY");
    }

    public void onKeyPressed(@NotNull KeyEvent event) throws IOException {
        if (event.getCode() == KeyCode.ENTER && client.getPlayer().isMaster() && client.getLobby().getNumOfPlayers() == 2) {
            onStartGame(event);
            event.consume();
            return;
        }

        if (event.getCode() == KeyCode.BACK_SPACE) {
            switchBackToStartScreen(event);
            event.consume();
            return;
        }

        event.consume();
    }
}