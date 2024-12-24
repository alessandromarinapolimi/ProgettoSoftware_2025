package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.ResourceManager;
import it.polimi.progettosoftware.server.model.User;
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
    private final List<LapillusButton> lapilliButtons = new ArrayList<>();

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

        // Create all buttons (0-8) and add them to the list
        for (int i = 0; i <= NUM_OUTER_BUTTONS; i++) {
            LapillusButton button = createButton(i);
            lapilliButtons.add(button);
        }

        // Add all buttons to the container
        circularButtonContainer.getChildren().addAll(lapilliButtons);

        // Bind the button positions to container size
        setupDynamicPositioning();
    }

    private @NotNull LapillusButton createButton(int index) {
        LapillusButton button = new LapillusButton(index);
        button.getStyleClass().add("circle-button");
        button.setOnAction(event -> togglePebble(button));
        return button;
    }

    private void setupDynamicPositioning() {
        circularButtonContainer.widthProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
        circularButtonContainer.heightProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
    }

    private void togglePebble(@NotNull LapillusButton button) {
        User player = client.getPlayer();

        if (!player.getTurnToken())
            return;

        String squad = "with-pebble-" + (player.isMaster() ? "black" : "white");

        if (button.getStyleClass().contains("with-pebble-" + (player.isMaster() ? "white" : "black")))
            return;

        if (!getLobby().isPreGameEnded()) {
            if (button.getStyleClass().contains(squad))
                return;
            button.getStyleClass().add(squad);
            client.sendMessages("LAPILLUSPLACED", button.getIndex());
            return;
        }
        // todo
        String squad1;
    }

    private void updateButtonPositions() {
        double containerWidth = circularButtonContainer.getWidth();
        double containerHeight = circularButtonContainer.getHeight();
        double scale = containerWidth / BASE_WINDOW_WIDTH;
        double currentButtonSize = BASE_BUTTON_SIZE * scale;

        // Update button sizes
        for (LapillusButton button : lapilliButtons) {
            button.setPrefSize(currentButtonSize, currentButtonSize);
            button.setMinSize(currentButtonSize, currentButtonSize);
            button.setMaxSize(currentButtonSize, currentButtonSize);
        }

        double centerX = containerWidth / 2;
        double centerY = containerHeight / 2;
        double radius = Math.min(centerX, centerY) * 0.57;

        // Position center button (index 8)
        LapillusButton centerButton = lapilliButtons.get(8);
        centerButton.setLayoutX(centerX - currentButtonSize / 2);
        centerButton.setLayoutY(centerY - currentButtonSize / 2);

        // Position outer buttons according to specified layout
        for (int i = 0; i < NUM_OUTER_BUTTONS; i++) {
            LapillusButton button = lapilliButtons.get(i);
            double x, y;

            switch (i) {
                case 0: // Bottom right
                    x = centerX + radius * Math.cos(Math.PI / 4);
                    y = centerY + radius * Math.sin(Math.PI / 4);
                    break;
                case 1: // Center right
                    x = centerX + radius;
                    y = centerY;
                    break;
                case 2: // Top right
                    x = centerX + radius * Math.cos(-Math.PI / 4);
                    y = centerY + radius * Math.sin(-Math.PI / 4);
                    break;
                case 3: // Top
                    x = centerX;
                    y = centerY - radius;
                    break;
                case 4: // Top left
                    x = centerX + radius * Math.cos(-3 * Math.PI / 4);
                    y = centerY + radius * Math.sin(-3 * Math.PI / 4);
                    break;
                case 5: // Center left
                    x = centerX - radius;
                    y = centerY;
                    break;
                case 6: // Bottom left
                    x = centerX + radius * Math.cos(3 * Math.PI / 4);
                    y = centerY + radius * Math.sin(3 * Math.PI / 4);
                    break;
                case 7: // Bottom
                    x = centerX;
                    y = centerY + radius;
                    break;
                default:
                    x = centerX;
                    y = centerY;
            }

            button.setLayoutX(x - currentButtonSize / 2);
            button.setLayoutY(y - currentButtonSize / 2);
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


    public void removeLapillus(int oldPosition, String style) {
        lapilliButtons.get(oldPosition).getStyleClass().remove(style);
    }

    public void placeLapillus(int newPosition, String style) {
        lapilliButtons.get(newPosition).getStyleClass().add(style);
    }
}

// Classe per il bottone con indice
class LapillusButton extends Button {
    private final int index;

    public LapillusButton(int index) {
        super();
        this.index = index;
    }

    public int getIndex() {
        return index;
    }
}