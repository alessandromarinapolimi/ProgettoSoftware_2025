package it.polimi.progettosoftware.client.view.GUI;

import it.polimi.progettosoftware.server.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ResultScreenController {
    @FXML private Label winnerLabel;
    @FXML private Label loserLabel;

    public void showResults(@NotNull List<User> players) {
        // Imposta l'etichetta del vincitore
        winnerLabel.setText(players.get(0).getUsername());
        winnerLabel.getStyleClass().add("winner");

        // Imposta l'etichetta del perdente
        loserLabel.setText(players.get(1).getUsername());
        loserLabel.getStyleClass().add("loser");
    }
}