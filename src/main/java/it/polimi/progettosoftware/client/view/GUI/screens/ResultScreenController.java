package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.ResourceManager;
import it.polimi.progettosoftware.server.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.List;

public class ResultScreenController extends GUIController {
    @FXML
    private StackPane root;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Label winnerLabel;
    @FXML
    private Label loserLabel;

    @FXML
    public void initialize() {
        resizeManager(root, backgroundImage);
        // Carica l'immagine di sfondo
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        backgroundImage.setPreserveRatio(true);
        backgroundImage.setFitWidth(720);
    }

    public void showResults(@NotNull List<User> players) {
        // Imposta l'etichetta del vincitore
        winnerLabel.setText(players.get(0).getUsername());
        winnerLabel.getStyleClass().add("winner");

        // Imposta l'etichetta del perdente
        loserLabel.setText(players.get(1).getUsername());
        loserLabel.getStyleClass().add("loser");
    }

    @FXML
    private void onMainMenuClicked() {
        try {
            // Torna allo start screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/StartScreen.fxml"));
            Parent startScene = loader.load();

            // Ottieni lo stage corrente
            Stage stage = (Stage) winnerLabel.getScene().getWindow();
            stage.setScene(new Scene(startScene));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onQuitClicked() {
        // Chiudi l'applicazione
        Stage stage = (Stage) winnerLabel.getScene().getWindow();
        stage.close();
    }
}