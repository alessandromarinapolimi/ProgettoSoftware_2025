package it.polimi.progettosoftware.client.view.GUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;

public class WaitingRoomScreenController extends GUIController {
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button startGameButton;
    @FXML
    private ImageView backgroundImage;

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

}