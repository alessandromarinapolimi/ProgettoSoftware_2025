package it.polimi.progettosoftware.client.view.GUI;

import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

public class StartScreenController extends GUIController {
    public Button newGameButton;
    public Button loadGameButton;
    public Button joinGameButton;
    public Button exitGameButton;
    public Label usernameWarningLabel;
    @FXML
    private ImageView backgroundImage;

    @FXML
    public void initialize() {
        // Carica l'immagine di sfondo
        backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
        backgroundImage.setPreserveRatio(true);
        backgroundImage.setFitWidth(800); // Imposta larghezza desiderata


        newGameButton.setDisable(true);
        usernameWarningLabel.setVisible(false);

        usernameField.textProperty().addListener((observableValue, oldValue, newValue) -> {
            if (newValue.length() > 12) {
                usernameField.setText(oldValue);
                usernameWarningLabel.setVisible(true);
            } else {
                boolean isValid = newValue.matches("^[a-zA-Z0-9_-]{3,12}$");
                newGameButton.setDisable(newValue.isEmpty() || !isValid);
                loadGameButton.setDisable(newValue.isEmpty() || !isValid);
                joinGameButton.setDisable(newValue.isEmpty() || !isValid);
                usernameWarningLabel.setVisible(!isValid);

                EventHandler<ActionEvent> switchToWaitingRoomHandler = event -> {
                    try {
                        switchToWaitingRoomScreen(event);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                };
                newGameButton.setOnAction(switchToWaitingRoomHandler);

                usernameField.setOnKeyPressed(event -> {
                    if (event.getCode() == KeyCode.ENTER && isValid)
                        switchToWaitingRoomHandler.handle(new ActionEvent(usernameField, null));
                });
            }
        });

        if (exitGameButton != null)
            Platform.runLater(() -> {
                exitGameButton.setOnAction(this::exitGame);
                Stage primaryStage = (Stage) exitGameButton.getScene().getWindow();
                if (primaryStage != null)
                    primaryStage.setOnCloseRequest(this::exitGame);
            });
    }

    /**
     * Method that switches the start screen to the waiting room screen when triggered the button "New Game".
     *
     * @throws IOException if an I/O exception occurs while loading the WaitingScreen.fxml file
     */
    public void switchToWaitingRoomScreen(@NotNull Event event) throws IOException {

        if (!client.getLobby().isInGame()) {
            if (client.getLobby().getNumOfPlayers() == 2) {

                String username = usernameField.getText();

                if (!client.getLobby().getPlayersUsernames().contains(username)) {
                    client.setPlayer(new User(username));

                    if (client.getLobby().getNumOfPlayers() == 0)
                        client.getPlayer().setMaster(true);

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WaitingRoomScreen.fxml"));
                    Parent root = loader.load();

                    WaitingRoomScreenController waitingRoomController = loader.getController();
                    client.setWaitingRoomController(waitingRoomController);

                    stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    //  stage.fullScreenProperty().addListener((observable, oldValue, newValue) -> waitingRoomController.setFullScreenBefore(newValue));
                    configureStage(stage, root, 800, 1500, stage.isFullScreen());
                    client.sendMessages("JOINLOBBY", username, "join", 2);

                } else {
                    showAlert("The username: " + username + " has already been taken");
                }
            } else {
                showAlert("The lobby is full");
            }
        } else {
            showAlert("Game already started");
        }
    }


    @FXML
    private void onNewGameClicked() {
        try {
            // Carica la schermata della waiting room
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WaitingRoomScreen.fxml"));
            Parent waitingRoomScene = loader.load();

            // Ottieni lo stage corrente
            Stage stage = (Stage) backgroundImage.getScene().getWindow();
            stage.setScene(new Scene(waitingRoomScene));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLoadGameClicked() {
        // Logica per caricare una partita salvata
        // Implementa la logica di caricamento partita
    }

    @FXML
    private void onJoinGameClicked() {
        // Logica per unirsi a una partita esistente
        // Potrebbe aprire un dialogo di selezione partita o simile
    }
}