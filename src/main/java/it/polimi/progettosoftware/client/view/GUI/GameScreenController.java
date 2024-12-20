package it.polimi.progettosoftware.client.view.GUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class GameScreenController extends GUIController {
    @FXML
    private StackPane root;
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
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        resizeManager(root, backgroundImage);
    }


    public void updateCenterTitle(String title) {
        centerTitleLabel.setText(title);
    }

    public void gameOver() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ResultScreen.fxml"));
            Parent resultScene = loader.load();
            Stage stage = (Stage) backgroundImage.getScene().getWindow();
            stage.setScene(new Scene(resultScene));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showConfetti() {
        // Confetti animation logic
    }
}