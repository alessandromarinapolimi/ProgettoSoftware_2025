package it.polimi.progettosoftware.client.view.GUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameScreenController extends GUIController {
    private static final int NUM_OUTER_BUTTONS = 8;
    private static final double BASE_BUTTON_SIZE = 60;
    private static final double BASE_WINDOW_WIDTH = 1280.0;
    private final List<Button> circleButtons = new ArrayList<>();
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
    private Pane circularButtonContainer;

    @FXML
    public void initialize() {
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        resizeManager(root, backgroundImage);
        // Create center button
        Button centerButton = createButton();
        circleButtons.add(centerButton);

        // Create outer buttons
        for (int i = 0; i < NUM_OUTER_BUTTONS; i++) {
            Button button = createButton();
            circleButtons.add(button);
        }

        // Add all buttons to the container
        circularButtonContainer.getChildren().addAll(circleButtons);

        // Bind the button positions to container size
        setupDynamicPositioning();
    }

    private Button createButton() {
        Button button = new Button();
        button.getStyleClass().add("circle-button");
        button.setOnAction(event -> togglePebble(button));
        return button;
    }

    private void setupDynamicPositioning() {
        // Bind center button position
        circularButtonContainer.widthProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
        circularButtonContainer.heightProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
    }

    private void togglePebble(@NotNull Button button) {
        String squad = client.getPlayer().isMaster() ? "black" : "white";
        if (button.getStyleClass().contains("with-pebble-" + squad)) {
            button.getStyleClass().remove("with-pebble-" + squad);
        } else {
            button.getStyleClass().add("with-pebble-" + squad);
        }
    }

    private void updateButtonPositions() {
        double containerWidth = circularButtonContainer.getWidth();
        double containerHeight = circularButtonContainer.getHeight();

        // Calcola la dimensione scalata del bottone
        double scale = containerWidth / BASE_WINDOW_WIDTH;
        double currentButtonSize = BASE_BUTTON_SIZE * scale;

        // Aggiorna le dimensioni di tutti i bottoni
        for (Button button : circleButtons) {
            button.setPrefSize(currentButtonSize, currentButtonSize);
            button.setMinSize(currentButtonSize, currentButtonSize);
            button.setMaxSize(currentButtonSize, currentButtonSize);
        }

        double centerX = containerWidth / 2;
        double centerY = containerHeight / 2;
        double radius = Math.min(centerX, centerY) * 0.57;

        // Aggiorna posizione bottone centrale
        Button centerButton = circleButtons.get(0);
        centerButton.setLayoutX(centerX - currentButtonSize / 2);
        centerButton.setLayoutY(centerY - currentButtonSize / 2);

        // Aggiorna posizione bottoni esterni
        for (int i = 0; i < NUM_OUTER_BUTTONS; i++) {
            Button button = circleButtons.get(i + 1);
            double angle = 2 * Math.PI * i / NUM_OUTER_BUTTONS - Math.PI / 2;

            double x = centerX + radius * Math.cos(angle) - currentButtonSize / 2;
            double y = centerY + radius * Math.sin(angle) - currentButtonSize / 2;

            button.setLayoutX(x);
            button.setLayoutY(y);
        }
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