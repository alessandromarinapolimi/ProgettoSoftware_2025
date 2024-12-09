package it.polimi.progettosoftware.client.view.GUI;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

public class StartScreenController {
    @FXML private VBox startGameMenu;

    @FXML
    private void onNewGameClicked() {
        // Logica per avviare una nuova partita
        // Aprire WaitingRoomScreenController
    }

    @FXML
    private void onLoadGameClicked() {
        // Logica per caricare una partita salvata
    }
}