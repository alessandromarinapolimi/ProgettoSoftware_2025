package it.polimi.progettosoftware.client.view.GUI;

import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class WaitingRoomScreenController extends GUIController {
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button startGameButton;
    @FXML
    private ImageView backgroundImage;
    private ArrayList<Label> playersLabel;

    @FXML
    public void initialize() {
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());

        backButton.setOnAction(event -> {
            try {
                switchBackToStartScreen(event);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        backButton.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.BACK_SPACE) {
                try {
                    switchBackToStartScreen(new ActionEvent(backButton, null));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        if (startGameButton != null) {
            // Initially hide start game button for non-masters
            if (!client.getPlayer().isMaster()) {
                startGameButton.setVisible(false);
                startGameButton.setManaged(false);
            }
            onStartGameEnter();
        }
    }

    public void updateLobbyView(Lobby lobby) {
        Platform.runLater(() -> {
            playerListViewClear();

            if (getPlayerListView() != null)
                for (User player : lobby.getPlayers())
                    getPlayerListView().getItems().add(player.getUsername());

            setWaitingRoomLabelText();

            if (getStartGameButton() != null) {
                // Only master can start game
                if (client.getPlayer().isMaster()) {
                    startGameButton.setVisible(true);
                    startGameButton.setManaged(true);
                    startGameButton.setDisable(lobby.getNumOfPlayers() < 2);
                } else {
                    startGameButton.setVisible(false);
                    startGameButton.setManaged(false);
                }
            }
        });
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
    private void onStartGameEnter() {
        if (startGameButton.getScene() != null)
            startGameButton.getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    boolean condition;
                    if (Objects.equals(client.getPersistentMode(), "join"))
                        condition = client.getPlayer().isMaster() && client.getLobby().getNumOfPlayers() == 2;
                    else
                        condition = client.getPlayer().isMaster() && client.getLobby().getNumOfPlayers() == 2;

                    if (condition) {
                        event.consume();
                        onStartGame();
                    } else if (!client.getPlayer().isMaster()) {
                        event.consume();
                    } else {
                        event.consume();
                    }
                }
            });
    }

    public ListView<String> getPlayerListView() {
        return playerListView;
    }

    public void playerListViewClear() {
        if (playerListView != null)
            playerListView.getItems().clear();
    }

    /**
     * Updates the waiting room based on the number of players in the lobby.
     * Shows the player's username, and marks the current user with "(You)".
     */
    public void setWaitingRoomLabelText() {
        Lobby lobby = client.getLobby();
        int numPlayers = lobby.getNumOfPlayers();
        String currentUsername = client.getPlayer().getUsername();

        Platform.runLater(() -> {
            if (playersLabel != null)
                for (int i = 0; i < 2; i++) {
                    if (i < numPlayers) {
                        User player = lobby.getPlayers().get(i);
                        String username = player.getUsername();
                        if (username.equals(currentUsername)) {
                            playersLabel.get(i).setText("Player " + (i + 1) + ": " + username + " (You)");
                        } else {
                            playersLabel.get(i).setText("Player " + (i + 1) + ": " + username);
                        }
                    } else {
                        playersLabel.get(i).setText("Waiting Player " + (i + 1) + "...");
                    }
                    playersLabel.get(i).setVisible(true);
                }
        });
    }

    public Button getStartGameButton() {
        return startGameButton;
    }


    /**
     * Method triggered when "< Back" button is clicked
     * Switches back to the previous screen from present screen.
     *
     * @param event the event that triggers this method is the button "< Back"
     * @throws IOException if an I/O exception occurs while loading the StartScreen.fxml file
     */
    public void switchBackToStartScreen(@NotNull Event event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/StartScreen.fxml"));
        Parent root = loader.load();

        StartScreenController startScreenController = loader.getController();
        client.setStartScreenController(startScreenController);

        if (client.getLobby().getNumOfPlayers() > 0)
            client.sendMessages("REMOVEPLAYERFROMLOBBY");
        client.sendMessages("ASKIFEMPTYLOBBY");

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        configureStage(stage, root, stage.isFullScreen());
    }


    /**
     * Sends a message to the server indicating that the client is ready to start the game.
     */
    public void onStartGame() {
        client.sendMessages("READYTOPLAY");
    }
}