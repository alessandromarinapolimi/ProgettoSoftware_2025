package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class WaitingRoomScreenController extends BaseScreenController {
    private String mode;
    @FXML
    private Button copyButton;
    @FXML
    private Label lobbyCodeLabel;
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button startNewGameButton;
    @FXML
    private Button startLoadGameButton;

    private static void playerQuit() {
        if (client.getLobby().getMode().equals("new")) client.sendMessages("REMOVEPLAYERFROMLOBBY");
        else client.sendMessages("LOADQUIT", client.getPlayer().isMaster());
        client.setPlayer(new User());
        client.setLobby(new Lobby());
    }

    @Override
    protected void initializeScreen() {
        Lobby lobby = client.getLobby();
        this.mode = lobby.getMode();
        updateLobbyView(lobby);
    }

    /**
     * Updates the waiting room based on the number of players in the lobby.
     * Shows the player's username, and marks the current user with "(You)".
     */
    public void updateLobbyView(Lobby lobby) {
        Platform.runLater(() -> {
            updatePlayerList(lobby);
            boolean isMaster = client.getPlayer().isMaster() || client.getPlayer().getId() == client.getLobby().getPlayers().getFirst().getId();
            updateStartGameButton(startNewGameButton, "new", isMaster, !lobby.playersWaiting());
            updateStartGameButton(startLoadGameButton, "load", isMaster, !lobby.playersWaiting());
            updateCode(lobby.getCode());
        });
    }

    private void updateCode(@NotNull String code) {
        String displayCode = code;
        if (code.startsWith("HOSTED")) {
            displayCode = code.substring(6);
        }

        if (lobbyCodeLabel != null) {
            lobbyCodeLabel.setText("Lobby code: " + displayCode);
        }
    }

    private void updatePlayerList(Lobby lobby) {
        if (playerListView == null) return;

        playerListView.getItems().clear();
        int currentUsername = client.getPlayer().getId();

        for (User player : lobby.getPlayers()) {
            String displayName = player.getUsername();
            if (player.getId() == currentUsername) {
                displayName += " (You)";
            }
            playerListView.getItems().add(displayName);
        }

        if (Objects.equals(mode, "load")) {
            playerListView.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);

                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);

                        if (getIndex() == 1) {
                            boolean shouldDisable = !lobby.playersWaiting();
                            setDisable(shouldDisable);
                            setStyle(shouldDisable ? "-fx-text-fill: gray;" : "");
                        } else {
                            setDisable(false);
                            setStyle("");
                        }
                    }
                }
            });
        }
    }

    @FXML
    void switchToMainMenuWaiting() {
        GUIController.changeScene("/fxml/StartScreen.fxml");
        playerQuit();
    }


    @FXML
    void onQuitClickedWaiting() {
        Platform.exit();
        if (client.getLobby() != null) {
            playerQuit();
        }
        client.sendMessages("QUIT");
    }

    private void updateStartGameButton(Button startButton, String mode, boolean isMaster, boolean hasNotEnoughPlayers) {
        if (startButton == null || !this.mode.equals(mode)) return;
        startButton.setVisible(isMaster);
        startButton.setManaged(isMaster);
        startButton.setDisable(hasNotEnoughPlayers);
    }


    /**
     * Sends a message to the server indicating that the client is ready to start the game.
     */
    public void onStartNewGame() {
        client.sendMessages("STARTNEWGAME");
    }

    public void onStartLoadGame() {
        client.sendMessages("STARTLOADGAME");
    }

    public void onKeyPressed(@NotNull KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER && client.getPlayer().isMaster() && client.getLobby().playersWaiting()) {
            if (this.mode.equals("load")) onStartLoadGame();
            else onStartNewGame();
            event.consume();
            return;
        }

        if (event.getCode() == KeyCode.BACK_SPACE) {
            switchToMainMenu();
            event.consume();
            return;
        }

        event.consume();
    }

    @FXML
    private void onCopyCode() {
        String code = client.getLobby().getCode();
        if (code.startsWith("HOSTED")) {
            code = code.substring(6);
        }
        final ClipboardContent content = new ClipboardContent();
        content.putString(code);
        Clipboard.getSystemClipboard().setContent(content);

        // Provide visual feedback
        copyButton.setText("Copied!");

        // Reset button text after a short delay
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                Platform.runLater(() -> copyButton.setText("Copy"));
            } catch (InterruptedException ignored) {
            }
        }).start();
    }
}