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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;

public class StartScreenController extends GUIController {
    @FXML
    private StackPane root;
    @FXML
    private Button newGameButton;
    @FXML
    private Button loadGameButton;
    @FXML
    private Button joinGameButton;
    @FXML
    private Button exitGameButton;
    @FXML
    private Label usernameWarningLabel;
    @FXML
    private ImageView backgroundImage;

    public Button getNewGameButton() {
        return newGameButton;
    }

    public Button getLoadGameButton() {
        return loadGameButton;
    }

    public Button getJoinGameButton() {
        return joinGameButton;
    }

    @FXML
    public void initialize() {
        resizeManager(root, backgroundImage);

        Platform.runLater(() -> {
            backgroundImage.setImage(ResourceManager.getInstance().getBoardImage());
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
                    newGameButton.setOnAction(switchToWaitingRoomHandler);// TODO fare join e new differenti
                    joinGameButton.setOnAction(switchToWaitingRoomHandler);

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
        });
    }

    /**
     * Method that switches the start screen to the waiting room screen when triggered the button "New Game".
     *
     * @throws IOException if an I/O exception occurs while loading the WaitingScreen.fxml file
     */
    public void switchToWaitingRoomScreen(@NotNull Event event) throws IOException {
        String username = usernameField.getText();

        // Validate lobby conditions
        if (getLobby().isInGame()) {
            showAlert("Game already started");
            return;
        }
        if (getLobby().getNumOfPlayers() == 2) {
            showAlert("The lobby is full");
            return;
        }
        if (getLobby().getPlayersUsernames().contains(username)) {
            showAlert("The username: " + username + " has already been taken");
            return;
        }

        // Create and set the player
        client.setPlayer(new User(username));

        // Load the waiting room
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WaitingRoomScreen.fxml"));
        Parent root = loader.load();

        // Get the controller and set it in the client
        WaitingRoomScreenController waitingRoomController = loader.getController();
        client.setWaitingRoomController(waitingRoomController);

        // Set the client in the waiting room controller
        setClient(client);

        // Configure and show the stage
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        configureStage(stage, root, stage.isFullScreen());

        // Send join lobby message
        client.sendMessages("JOINLOBBY", username, "join", 2);
    }


    public void loadGame(@NotNull ActionEvent event) throws IOException {

        String username = usernameField.getText();


        client.setPlayer(new User(username));

        if (client.getLobby().getNumOfPlayers() == 0)
            client.getPlayer().setMaster(true);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Game File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("JSON Files", "*.json"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File initialDirectory = new File(System.getProperty("user.dir"), "saves");
        fileChooser.setInitialDirectory(initialDirectory);

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null) return;

        if (!client.getLobby().getPlayers().isEmpty()) {
            showAlert("A lobby has just been created");
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WaitingRoomScreen.fxml"));
        Parent root = loader.load();

        WaitingRoomScreenController waitingRoomController = loader.getController();
        client.setWaitingRoomController(waitingRoomController);

        //  stage.fullScreenProperty().addListener((observable, oldValue, newValue) -> waitingRoomController.setFullScreenBefore(newValue));
        configureStage(stage, root, stage.isFullScreen());
        client.sendMessages("JOINLOBBY", username, "load", selectedFile.getName());
        client.sendMessages("ASKMODE");


    }

}