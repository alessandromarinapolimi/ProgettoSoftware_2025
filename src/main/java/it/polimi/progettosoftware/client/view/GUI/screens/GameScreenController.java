package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.objects.LapillusButton;
import it.polimi.progettosoftware.server.model.Board;
import it.polimi.progettosoftware.server.model.User;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class GameScreenController extends BaseScreenController {
    private static final double BASE_BUTTON_SIZE = 60;
    private static final double BASE_WINDOW_WIDTH = 1280.0;
    private final List<LapillusButton> lapilliButtons;
    @FXML
    private Button saveButton;
    @FXML
    private Button backButton;
    @FXML
    private Label player1Label;
    @FXML
    private Label player2Label;
    @FXML
    private Label centerTitleLabel;
    @FXML
    private Pane circularButtonContainer;
    @FXML
    private Label escapeLabel;
    @FXML
    private VBox escMenu;
    @FXML
    private AnchorPane chatContainer;
    @FXML
    private HBox chatHeader;
    @FXML
    private Region rightResize;
    @FXML
    private Region bottomResize;
    @FXML
    private Region cornerResize;
    @FXML
    private ListView<String> chatListView;
    @FXML
    private TextField messageInput;
    private double dragDeltaX, dragDeltaY;
    private double initialX, initialY;
    private double initialWidth, initialHeight;

    public GameScreenController() {
        lapilliButtons = new ArrayList<>();
    }

    public Pane getCircularButtonContainer() {
        return circularButtonContainer;
    }

    @Override
    protected void initializeScreen() {
        setupLapillusButtons();
        setupPlayerLabels();
        setupEscapeNotice();
        setupChat();
        turn(client.getPlayer());
        escMenu.setVisible(false);
        if (client.getLobby().getMode().equals("load"))
            loadGame();
    }

    private void setupChat() {
        // Setup chat dragging
        chatHeader.setOnMousePressed(event -> {
            dragDeltaX = chatContainer.getLayoutX() - event.getSceneX();
            dragDeltaY = chatContainer.getLayoutY() - event.getSceneY();
        });

        chatHeader.setOnMouseDragged(event -> {
            double newX = event.getSceneX() + dragDeltaX;
            double newY = event.getSceneY() + dragDeltaY;

            // Mantieni la chat all'interno dei bordi della finestra
            double maxX = root.getWidth() - chatContainer.getWidth() - 20; // 20 è il padding
            double maxY = root.getHeight() - chatContainer.getHeight() - 20;

            newX = Math.max(20, Math.min(newX, maxX));
            newY = Math.max(20, Math.min(newY, maxY));

            AnchorPane.setLeftAnchor(chatContainer, newX);
            AnchorPane.setTopAnchor(chatContainer, newY);
            // Rimuovi gli anchor right e bottom quando si trascina
            AnchorPane.setRightAnchor(chatContainer, null);
            AnchorPane.setBottomAnchor(chatContainer, null);
        });

        // Setup chat resizing
        setupResizeHandle(rightResize, true, false);
        setupResizeHandle(bottomResize, false, true);
        setupResizeHandle(cornerResize, true, true);

        // Initial setup to make sure chat is properly positioned
        Platform.runLater(() -> {
            double initX = root.getWidth() - chatContainer.getPrefWidth() - 20;
            double initY = root.getHeight() - chatContainer.getPrefHeight() - 20;
            AnchorPane.setLeftAnchor(chatContainer, initX);
            AnchorPane.setTopAnchor(chatContainer, initY);
        });
    }


    private void setupResizeHandle(@NotNull Region handle, boolean allowWidth, boolean allowHeight) {
        handle.setOnMousePressed(event -> {
            event.consume();
            initialWidth = chatContainer.getWidth();
            initialHeight = chatContainer.getHeight();
            dragDeltaX = event.getSceneX();
            dragDeltaY = event.getSceneY();
        });

        handle.setOnMouseDragged(event -> {
            event.consume();
            if (allowWidth) {
                double deltaX = event.getSceneX() - dragDeltaX;
                double newWidth = initialWidth + deltaX;
                if (newWidth >= chatContainer.getMinWidth() && newWidth <= chatContainer.getMaxWidth()) {
                    chatContainer.setPrefWidth(newWidth);
                }
            }

            if (allowHeight) {
                double deltaY = event.getSceneY() - dragDeltaY;
                double newHeight = initialHeight + deltaY;
                if (newHeight >= chatContainer.getMinHeight() && newHeight <= chatContainer.getMaxHeight()) {
                    chatContainer.setPrefHeight(newHeight);
                }
            }
        });
    }

    @FXML
    private void toggleChat() {
        chatContainer.setVisible(!chatContainer.isVisible());
    }

    @FXML
    private void sendMessage() {
        String message = messageInput.getText().trim();
        if (!message.isEmpty()) {
            chatListView.getItems().add(client.getPlayer().getUsername() + ": " + message);
            messageInput.clear();
            // Here you would also send the message to other players
            // client.sendMessages("CHAT", message);
        }
    }

    @Override
    protected void handleEscapeKey() {
        toggleEscMenu();
    }

    private void setupEscapeNotice() {
        PauseTransition initialDelay = new PauseTransition(Duration.millis(100));
        initialDelay.setOnFinished(event -> {
            escapeLabel.setVisible(true);

            PauseTransition hideDelay = new PauseTransition(Duration.seconds(5));
            hideDelay.setOnFinished(e -> escapeLabel.setVisible(false));
            hideDelay.play();
        });
        initialDelay.play();
    }

    private void toggleEscMenu() {
        escMenu.setVisible(!escMenu.isVisible());
    }

    @FXML
    private void closeEscMenu() {
        escMenu.setVisible(false);
    }

    private void loadGame() {
        for (int i = 0; i < 9; i++) {
            Board board = client.getBoard();
            if (!board.getAvailablePositions()[i])
                placeLapillus(i, "with-pebble-" + board.getLapilli().get(i).getColor());
        }
    }

    public List<LapillusButton> getLapilliButtons() {
        return lapilliButtons;
    }

    public void setCenterTitleLabel(String text) {
        this.centerTitleLabel.setText(text);
    }

    private void setupPlayerLabels() {
        ArrayList<User> players = getLobby().getPlayers();
        if (player1Label == null || player2Label == null || players.size() < 2) return;
        player1Label.setText(players.get(0).getUsername() + (players.get(0).getId() == client.getPlayer().getId() ? " (You)" : ""));
        player2Label.setText(players.get(1).getUsername() + (players.get(1).getId() == client.getPlayer().getId() ? " (You)" : ""));
    }

    private @NotNull LapillusButton createButton(int index) {
        LapillusButton button = new LapillusButton(index);
        button.getStyleClass().add("circle-button");
        button.setOnAction(event -> togglePebble(button));
        return button;
    }

    private void setupLapillusButtons() {
        // Create all buttons (0-8) and add them to the list
        for (int i = 0; i <= 8; i++) {
            LapillusButton button = createButton(i);
            lapilliButtons.add(button);
        }

        // Add all buttons to the container
        circularButtonContainer.getChildren().addAll(lapilliButtons);

        circularButtonContainer.widthProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
        circularButtonContainer.heightProperty().addListener((obs, oldVal, newVal) -> updateButtonPositions());
    }

    private void showAvailablePositions(int index) {
        // Caso speciale per index = 8 (centro)
        if (index == 8) {
            for (int i = 0; i < 8; i++) isLapillusButtonEmpty(i);
            return;
        }

        // Controllo posizione centrale e opposta
        if (isLapillusButtonEmpty(8)) isLapillusButtonEmpty(index < 4 ? index + 4 : index - 4);

        // Scansione in senso orario e antiorario usando un contatore
        applyAvailable((index + 1) % 8, 1);
        applyAvailable((index + 7) % 8, 7);
    }

    private void applyAvailable(int counter, int i) {
        while (isLapillusButtonEmpty(counter)) counter = (counter + i) % 8;
    }

    private boolean isLapillusButtonEmpty(int i) {
        if (lapilliButtons.get(i).getStyleClass().contains("with-pebble-black") || lapilliButtons.get(i).getStyleClass().contains("with-pebble-white"))
            return false;
        lapilliButtons.get(i).getStyleClass().add("available-position");
        return true;
    }

    private void togglePebble(@NotNull LapillusButton button) {
        User player = client.getPlayer();

        if (!player.getTurnToken())
            return;

        String squad = "with-pebble-" + (player.isMaster() ? "black" : "white");


        if (getLobby().isPreGameEnded()) {
            if (button.getStyleClass().contains("available-position")) {
                int oldPosition = lapilliButtons.stream().filter(b -> b.getStyleClass().contains("selected-lapillus")).mapToInt(LapillusButton::getIndex).findFirst().orElse(-1);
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

    public void turn(User player) {
        String turnText = "";
        for (User user : client.getLobby().getPlayers()) {
            if (user.getTurnToken()) {
                turnText = user.getId() == player.getId()
                        ? "It's your turn"
                        : "It's " + user.getUsername() + "'s turn";
                break;
            }
        }
        centerTitleLabel.setText(turnText);
    }


    public void clearLapillusButtons() {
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
        for (int i = 0; i < 8; i++) {
            LapillusButton button = lapilliButtons.get(i);
            double x, y;

            y = switch (i) {
                case 0 -> {
                    x = centerX + radius * Math.cos(Math.PI / 4);
                    yield centerY + radius * Math.sin(Math.PI / 4);
                }
                case 1 -> {
                    x = centerX + radius;
                    yield centerY;
                }
                case 2 -> {
                    x = centerX + radius * Math.cos(-Math.PI / 4);
                    yield centerY + radius * Math.sin(-Math.PI / 4);
                }
                case 3 -> {
                    x = centerX;
                    yield centerY - radius;
                }
                case 4 -> {
                    x = centerX + radius * Math.cos(-3 * Math.PI / 4);
                    yield centerY + radius * Math.sin(-3 * Math.PI / 4);
                }
                case 5 -> {
                    x = centerX - radius;
                    yield centerY;
                }
                case 6 -> {
                    x = centerX + radius * Math.cos(3 * Math.PI / 4);
                    yield centerY + radius * Math.sin(3 * Math.PI / 4);
                }
                case 7 -> {
                    x = centerX;
                    yield centerY + radius;
                }
                default -> {
                    x = centerX;
                    yield centerY;
                }
            };

            button.setLayoutX(x - currentButtonSize / 2);
            button.setLayoutY(y - currentButtonSize / 2);
        }
    }

    public void removeLapillus(int oldPosition, String style) {
        lapilliButtons.get(oldPosition).getStyleClass().remove(style);
    }

    public void placeLapillus(int newPosition, String style) {
        lapilliButtons.get(newPosition).getStyleClass().add(style);
    }


    public Button getBackButton() {
        return backButton;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public void onSaveCLicked() {
        client.sendMessages("SAVEGAME");
    }

}

