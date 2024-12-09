package it.polimi.progettosoftware.client.view.GUI;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;

public class WaitingRoomScreenController {
    @FXML private ListView<String> playerListView;
    @FXML private Button startGameButton;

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
        // Logica per avviare la partita
        // Chiudi questo menu con animazione
        // Mostra GameScreenController
    }
}