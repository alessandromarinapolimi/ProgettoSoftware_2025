package it.polimi.progettosoftware.client.view.GUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;

public class GameScreenController extends GUIController {
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Label player1Label;
    @FXML
    private Label player2Label;
    @FXML
    private Label centerTitleLabel;

    @FXML
    public void initialize() {
        // Carica l'immagine di sfondo
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        backgroundImage.setPreserveRatio(true);
        backgroundImage.setFitWidth(800);

        setupPlayerLabels();
    }

    private void setupPlayerLabels() {
        player1Label.setText("Giocatore 1");
        player2Label.setText("Giocatore 2");
    }

    public void updateCenterTitle(String title) {
        centerTitleLabel.setText(title);
    }

    public void gameOver() {
        try {
            // Carica la schermata dei risultati
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ResultScreen.fxml"));
            Parent resultScene = loader.load();

            // Ottieni lo stage corrente
            Stage stage = (Stage) backgroundImage.getScene().getWindow();
            stage.setScene(new Scene(resultScene));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showConfetti() {
        // Logica per mostrare i coriandoli
    }
}