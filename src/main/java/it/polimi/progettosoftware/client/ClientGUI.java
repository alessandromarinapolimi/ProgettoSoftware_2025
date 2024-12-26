package it.polimi.progettosoftware.client;


import it.polimi.progettosoftware.client.view.GUI.GUIApplication;
import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.screens.*;
import it.polimi.progettosoftware.server.ConnectionUtil;
import it.polimi.progettosoftware.server.model.Board;
import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

/**
 * ClientGUI handles the graphical user interface (GUI) for the client side of the game.
 * It communicates with the server, updates the game state, and responds to user interactions.
 */
@SuppressWarnings("SpellCheckingInspection")
public class ClientGUI extends Client implements Runnable {

    protected static StartScreenController startScreenController;
    protected static WaitingRoomScreenController waitingRoomController;
    protected static GameScreenController mainGameController;
    protected ResultScreenController resultScreenController;
    protected Stage stage;

    public ClientGUI(@NotNull Socket socket) throws IOException {
        waitingRoomController = new WaitingRoomScreenController();
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
        player = new User();
        this.ping = true;
        this.socket = socket;
        this.disconnection = false;
    }

    public static void launch(String[] args, String ipAddress) throws IOException {
        // Use Platform.startup to ensure JavaFX Toolkit is initialized
        Platform.startup(() -> {
            try {
                // Set up connection
                conn = new ConnectionUtil();
                conn.setHost(ipAddress);

                // Create socket connection
                Socket socket = new Socket(conn.host, conn.port);
                ClientGUI client = new ClientGUI(socket);

                // Send initial connection message
                client.sendMessages("CONNECTION");

                // Create and start client thread
                Thread clientThread = new Thread(client);
                clientThread.setDaemon(true); // Set as daemon thread to allow application to exit
                clientThread.start();

                // Set the client for the GUIApplication
                GUIApplication.setClient(client);
            } catch (IOException e) {
                // Handle connection errors
                System.err.println("Failed to establish connection: " + e.getMessage());
                Platform.exit();
            }
        });

        // Launch the JavaFX application
        GUIApplication.main(args);
    }

    private static void changeScene(Lobby lobby) {
        Platform.runLater(() -> {
            if (startScreenController != null && !lobby.isInGame())
                GUIController.changeScene("/fxml/WaitingRoomScreen.fxml");
            if (waitingRoomController != null && lobby.isWaiting())
                waitingRoomController.updateLobbyView(lobby);
        });
    }

    public void run() {
        System.out.println("Client started");
        while (!disconnection) {
            try {
                List<Object> streamObjects = readObjects(in);
                if (!streamObjects.isEmpty()) {
                    System.out.println(streamObjects.get(0));
                    if (streamObjects.get(0) == null)
                        streamObjects.set(0, "CLOSE");
                    handleResponse(streamObjects);
                }
                if (disconnection)
                    break;
            } catch (EOFException e) {
                disconnection = true;
                throw new RuntimeException(e);
            } catch (ClassNotFoundException | IOException | InterruptedException e) {
                System.out.println("Server closed");
                disconnection = true;
            }
        }
        try {
            in.close();
            out.close();
            socket.close();
        } catch (IOException e) {
            System.out.println();
        }
    }

    /**
     * Handles responses from the server based on the received stream of objects.
     *
     * @param streamObjects the list of objects received from the server
     */
    @Override
    public void handleResponse(@NotNull List<Object> streamObjects) throws InterruptedException {
        switch (streamObjects.get(0).toString()) {
            case "PING":
                Thread.sleep(100);
                sendMessages("PINGRESPONSE");
                break;
            case "PONGRESPONSE":
                this.ping = true;
                break;
            case "UPDATELOBBYCHANGESCENE":
                updateLobbyChangeScene((Lobby) streamObjects.get(1));
                break;
            case "UPDATELOBBY":
                Lobby lobby = (Lobby) streamObjects.get(1);
                updateLobby(lobby);
                if (lobby.getPlayers().get(0).getUsername().equals(player.getUsername()))
                    changeScene(lobby);
                break;
            case "UPDATELOBBYGAMEENDED": // todo forse da togliere
                updateLobbyEnd((Lobby) streamObjects.get(1));
                break;
            case "UPDATEBOARD":
                updateBoard((Board) streamObjects.get(1));
                break;
            case "LAPILLUSPLACED":
                updateBoardPlaceLapillus((Board) streamObjects.get(1), (int) streamObjects.get(2));
                break;
            case "LAPILLUSMOVED":
                updateBoardMoveLapillus((Board) streamObjects.get(1), (int) streamObjects.get(2), (int) streamObjects.get(3));
                break;
            case "STARTGAME":
                startGame();
                break;
            case "ENDGAME":
                endGame((Lobby) streamObjects.get(1));
                break;
            case "ASKMODERESPONSE": // todo da rifare
                persistentMode = (String) streamObjects.get(1);
                break;
            case "DISABLEALL": // todo da rifare
                if (mainGameController != null)
                    disableAll((String) streamObjects.get(1), false);
                break;
            case "STARTPINGING":
                //   new Thread(this::pong).start();
                break;


//            case "UPDATEPLAYER":
//                updatePlayer((User) streamObjects.get(1));
//                break;
//            case "SHOWALERT":
//                showAlert((String) streamObjects.get(1));
//                break;
//            case "RESETLOBBY":
//                lobby.removeAllPlayers();
//                lobby.setIsInGame(false);
//                break;

            //case "GAMECLOSED":
            //   if (lobby.getPlayers().contains(player))
            //      player.setGameClosed(true);
            //   break;


            default:
                break;
        }
    }

    @Override
    public void pong() {
        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                if (ping) {
                    ping = false;
                    sendMessages("PONG");
                } else {
                    showAlert("DISCONNECTED FROM SERVER");
                    disableAll(player.getUsername(), true);
                    disconnection = true;
                    timer.cancel();
                }
            }
        };
        timer.scheduleAtFixedRate(task, 10000, 10000);
    }

    /**
     * Disables all GUI elements when a player is disconnected.
     *
     * @param username          the username of the disconnected player
     * @param disableQuitButton true to disable the quit button, false otherwise
     */
    public void disableAll(String username, boolean disableQuitButton) {
        Platform.runLater(() -> {
//            if (lobby.isInGame()) {
//                mainGameController.guideLabel.setText(username + " DISCONNECTED FROM THE GAME");
//                mainGameController.handPane.setDisable(true);
//                mainGameController.saveGameButton.setDisable(true);
//                mainGameController.confirmButton.setDisable(true);
//                mainGameController.gameScreenPane.setDisable(true);
//                mainGameController.gameScrollPane.setDisable(true);
//                mainGameController.drawDecksPane.setDisable(true);
//                mainGameController.confirmButton.setVisible(false);
//                if (disableQuitButton)
//                    mainGameController.quitGameButton.setDisable(true);
//                if (resultScreenController != null)
//                    if (resultScreenController.closeGameButton != null)
//                        resultScreenController.closeGameButton.setDisable(true);
//            } else {
//                if (startScreenController != null) {
//                    if (startScreenController.numberOfPlayers != null) {
//                        startScreenController.numberOfPlayers.setDisable(true);
//                        startScreenController.joinGameButton.setDisable(true);
//                        startScreenController.loadGameButton.setDisable(true);
//                        startScreenController.usernameField.setDisable(true);
//                    }
//                }
//                if (waitingRoomController != null) {
//                    if (waitingRoomController.startGameButton != null) {
//                        waitingRoomController.startGameButton.setDisable(true);
//                        waitingRoomController.backButton.setDisable(true);
//                    }
//                }
//            }
        });
    }

    @Override
    public void endGame(Lobby lobby) {
        updateLobby(lobby);
        Platform.runLater(() -> {
            GUIController.changeScene("/fxml/ResultScreen.fxml");
        });
    }

    /**
     * update board with the board sent by the client handler
     */
    @Override
    public void updateBoard(Board boardParam) {
        board = boardParam;
    }

    @Override
    public void updateBoardPlaceLapillus(Board boardParam, int position) {
        board = boardParam;
        Platform.runLater(() -> {
            String squad = "with-pebble-" + getBoard().getLapilli().get(position).getColor();
            mainGameController.clearLapillusButtons();
            mainGameController.placeLapillus(position, squad);
        });
    }

    @Override
    public void updateBoardMoveLapillus(Board boardParam, int newPosition, int oldPosition) {
        board = boardParam;
        Platform.runLater(() -> {
            String squad = "with-pebble-" + getBoard().getLapilli().get(newPosition).getColor();

            mainGameController.getLapilliButtons().get(oldPosition).getStyleClass().remove(squad);
            mainGameController.removeLapillus(oldPosition, squad);

            mainGameController.clearLapillusButtons();
            mainGameController.placeLapillus(newPosition, squad);
        });
    }

    /**
     * update player with the player sent by client handler
     */
    @Override
    public void updatePlayer(User playerParam) {
        player = playerParam;
    }

    /**
     * set gameAlreadyStarted
     * update player on client handler
     * change scene from waitingRoomScreen.fxml to gameScreen.fxml
     */
    public void startGame() {
        GUIController.changeScene("/fxml/GameScreen.fxml");
    }

    /**
     * show alert into GUI
     */
    public void showAlert(String alert) {
        if (!(Objects.equals(alert, "a lobby has just been created") && player.isMaster()))
            GUIApplication.showAlert(alert);
    }

    public void setScreenController(@NotNull BaseScreenController controller) {
        switch (controller) {
            case StartScreenController c -> startScreenController = c;
            case WaitingRoomScreenController c -> waitingRoomController = c;
            case GameScreenController c -> mainGameController = c;
            case ResultScreenController c -> resultScreenController = c;
            default -> throw new IllegalArgumentException(
                    "Unknown controller type: " + controller.getClass().getName()
            );
        }
    }

    /**
     * Updates the lobby and changes the scene if necessary.
     *
     * @param lobby the updated lobby
     */
    @Override
    public void updateLobbyChangeScene(Lobby lobby) {
        updateLobby(lobby);
        changeScene(lobby);
    }

    @Override
    public void updateLobbyEnd(Lobby lobby) {
        updateLobby(lobby);
        Platform.runLater(() -> {
            if (mainGameController != null)
                endGame(lobby); // todo codice duplicato da togliere
        });
    }

    @Override
    public void updateLobby(Lobby lobbyParam) {
        lobby = lobbyParam;
        player = lobby.getPlayers().stream()
                .filter(p -> p.getUsername().equals(player.getUsername()))
                .findFirst()
                .orElse(player);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}