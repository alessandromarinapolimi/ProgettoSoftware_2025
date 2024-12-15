package it.polimi.progettosoftware.client.view.GUI;

import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class WaitingRoomScreenController extends GUIController {
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button startGameButton;
    @FXML
    private ImageView backgroundImage;
    private ArrayList<Label> playersLabel;

    @FXML
    public void initialize() {
        // Carica l'immagine di sfondo
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        backgroundImage.setPreserveRatio(true);
        backgroundImage.setFitWidth(800);
    }

    public void addPlayer(String playerName) {
        playerListView.getItems().add(playerName);
        checkLobbyStatus();
    }

    private void checkLobbyStatus() {
        // Se la lobby è piena, abilita il bottone "Avvia"
        startGameButton.setDisable(playerListView.getItems().size() < 2);
    }

    @FXML
    private void onStartGameClicked() {
        try {
            // Carica la schermata di gioco
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/GameScreen.fxml"));
            Parent gameScene = loader.load();

            // Ottieni lo stage corrente
            Stage stage = (Stage) startGameButton.getScene().getWindow();
            stage.setScene(new Scene(gameScene));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ListView<String> getPlayerListView() {
        return playerListView;
    }

    public void playerListViewClear() {
        if (playerListView != null)
            playerListView.getItems().clear();
    }

    /**
     * Updates the waiting room based on the number of players in the lobby.
     * Shows the player's username, and marks the current user with "(You)".
     */
    public void setWaitingRoomLabelText() {
        Lobby lobby = client.getLobby();
        int numPlayers = lobby.getNumOfPlayers();
        String currentUsername = client.getPlayer().getUsername();

        Platform.runLater(() -> {
            if (playersLabel != null)
                for (int i = 0; i < 2; i++) {
                    if (i < numPlayers) {
                        User player = lobby.getPlayers().get(i);
                        String username = player.getUsername();
                        if (username.equals(currentUsername)) {
                            playersLabel.get(i).setText("Player " + (i + 1) + ": " + username + " (You)");
                        } else {
                            playersLabel.get(i).setText("Player " + (i + 1) + ": " + username);
                        }
                    } else {
                        playersLabel.get(i).setText("Waiting Player " + (i + 1) + "...");
                    }
                    playersLabel.get(i).setVisible(true);
                }
        });
    }

    public Button getStartGameButton() {
        return startGameButton;
    }

    public void updateLobbyView(Lobby lobby) {
        Platform.runLater(() -> {
            // Clear existing items
            playerListViewClear();

            // Add players' usernames to the list view
            for (User player : lobby.getPlayers()) {
                if (getPlayerListView() != null)
                    getPlayerListView().getItems().add(player.getUsername());
            }

            setWaitingRoomLabelText();

            // Enable/disable start game button based on number of players
            if (getStartGameButton() != null)
                if (Objects.equals(client.getPersistentMode(), "join"))
                    getStartGameButton().setDisable(lobby.getNumOfPlayers() <= 1);
                else
                    getStartGameButton().setDisable(lobby.getNumOfPlayers() < 2);
        });
    }
}