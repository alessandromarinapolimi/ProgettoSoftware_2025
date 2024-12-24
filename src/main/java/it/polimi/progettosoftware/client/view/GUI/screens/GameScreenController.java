package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.ResourceManager;
import it.polimi.progettosoftware.server.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.jetbrains.annotations.NotNull;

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
        setupLapillusButtons();
        setupPlayerLabels();
    }

    private void setupPlayerLabels() {
        if (player1Label == null || player2Label == null) return;
        ArrayList<User> players = getLobby().getPlayers();
        player1Label.setText(players.get(0).getUsername() + (players.get(0).getUsername().equals(client.getPlayer().getUsername()) ? " (You)" : ""));
        player2Label.setText(players.get(1).getUsername() + (players.get(1).getUsername().equals(client.getPlayer().getUsername()) ? " (You)" : ""));
    }

    private @NotNull LapillusButton createButton(int index) {
        LapillusButton button = new LapillusButton(index);
        button.getStyleClass().add("circle-button");
        button.setOnAction(event -> togglePebble(button));
        return button;
    }

    private void setupLapillusButtons() {
        // Create all buttons (0-8) and add them to the list
        for (int i = 0; i <= NUM_OUTER_BUTTONS; i++) {
            LapillusButton button = createButton(i);
            lapilliButtons.add(button);
        }

        // Add all buttons to the container
        circularButtonContainer.getChildren().addAll(lapilliButtons);

        circularButtonContainer.widthProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
        circularButtonContainer.heightProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
    }

    private void showAvailablePositions(int index) {
        if (index == NUM_OUTER_BUTTONS) {
            for (int i = 0; i < NUM_OUTER_BUTTONS; i++) {
                if (!isLapillusButtonNotEmpty(i))
                    lapilliButtons.get(i).getStyleClass().add("available-position");
            }
            return;
        }

        if (!isLapillusButtonNotEmpty(NUM_OUTER_BUTTONS)) {
            lapilliButtons.get(NUM_OUTER_BUTTONS).getStyleClass().add("available-position");
            int oppositeIndex = index + (index < 4 ? 4 : -4);
            if (!isLapillusButtonNotEmpty(oppositeIndex))
                lapilliButtons.get(oppositeIndex).getStyleClass().add("available-position");
        }

        for (int i = index + 1; i < NUM_OUTER_BUTTONS; i++) {
            if (isLapillusButtonNotEmpty(i))
                break;
            lapilliButtons.get(i).getStyleClass().add("available-position");
        }

        for (int i = index - 1; i >= 0; i--) {
            if (isLapillusButtonNotEmpty(i))
                return;
            lapilliButtons.get(i).getStyleClass().add("available-position");
            if (i - 1 < 0) i = NUM_OUTER_BUTTONS;
        }
    }

    private boolean isLapillusButtonNotEmpty(int i) {
        return lapilliButtons.get(i).getStyleClass().contains("with-pebble-black") || lapilliButtons.get(i).getStyleClass().contains("with-pebble-white");
    }

    private void togglePebble(@NotNull LapillusButton button) {

        User player = client.getPlayer();

        if (!player.getTurnToken())
            return;

        String squad = "with-pebble-" + (player.isMaster() ? "black" : "white");

        //todo logica pass turn estetico

        if (getLobby().isPreGameEnded()) {
            if (button.getStyleClass().contains("available-position")) {
                int oldPosition = lapilliButtons.stream().filter(b -> b.getStyleClass().contains("selected-lapillus")).mapToInt(LapillusButton::getIndex).findFirst().orElse(-1);
                lapilliButtons.get(oldPosition).getStyleClass().remove(squad);
                clearLapillusButtons();
                client.sendMessages("LAPILLUSMOVED", button.getIndex(), oldPosition);
                return;
            }

            clearLapillusButtons();

            if (!button.getStyleClass().contains(squad))
                return;

            if (!button.getStyleClass().contains("selected-lapillus")) {
                button.getStyleClass().add("selected-lapillus");
                showAvailablePositions(button.getIndex());
                return;
            }

            return;
        }

        if (button.getStyleClass().contains("with-pebble-black") || button.getStyleClass().contains("with-pebble-white"))
            return;
        button.getStyleClass().add(squad);
        client.sendMessages("LAPILLUSPLACED", button.getIndex());
    }

    private void clearLapillusButtons() {
        for (LapillusButton b : lapilliButtons) {
            b.getStyleClass().remove("available-position");
            b.getStyleClass().remove("selected-lapillus");
        }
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

    public void showConfetti() {
        // Confetti animation logic
    }


    public void removeLapillus(int oldPosition, String style) {
        lapilliButtons.get(oldPosition).getStyleClass().remove(style);
    }

    public void placeLapillus(int newPosition, String style) {
        lapilliButtons.get(newPosition).getStyleClass().add(style);
    }

    static class LapillusButton extends Button {
        private final int index;

        public LapillusButton(int index) {
            super();
            this.index = index;
        }

        public int getIndex() {
            return index;
        }
    }
}

