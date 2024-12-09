package it.polimi.progettosoftware.client.view.GUI;


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;

public class GameScreenController {
    @FXML private AnchorPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Label player1Label;
    @FXML private Label player2Label;
    @FXML private Label centerTitleLabel;


    public void initialize() {
        // Configurazione iniziale del controller
        setupBackgroundImage();
        setupPlayerLabels();
    }

    private void setupBackgroundImage() {
        // Carica l'immagine di sfondo
        // backgroundImage.setImage(new Image("path/to/background.jpg"));
    }

    private void setupPlayerLabels() {
        player1Label.setText("Giocatore 1");
        player2Label.setText("Giocatore 2");
    }

    public void updateCenterTitle(String title) {
        centerTitleLabel.setText(title);
    }

    public void showConfetti() {
        // Logica per mostrare i coriandoli
    }
}