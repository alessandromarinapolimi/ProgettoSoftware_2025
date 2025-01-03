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
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * ClientGUI handles the graphical user interface (GUI) for the client side of the game.
 * It communicates with the server, updates the game state, and responds to user interactions.
 */
public class ClientGUI extends Client implements Runnable {

    protected static StartScreenController startScreenController;
    protected static WaitingRoomScreenController waitingRoomController;
    protected static GameScreenController mainGameController;
    protected ResultScreenController resultScreenController;
    protected Stage stage;
    private Timer pingTimer;

    public ClientGUI(@NotNull Socket socket) throws IOException {
        super();
        waitingRoomController = new WaitingRoomScreenController();
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
        this.socket = socket;
    }

    public static void launch(String[] args, String ipAddress) throws IOException {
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

    private void changeScene(Lobby lobby) {
        Platform.runLater(() -> {
            if (lobby == null || lobby.getScreen().equals("start")) {
                this.setPlayer(new User());
                GUIController.changeScene("/fxml/StartScreen.fxml");
                return;
            }

            if (lobby.getScreen().equals("game") || lobby.getScreen().equals("result"))
                return;

            if (lobby.getScreen().equals("waiting") && lobby.isWaiting()) {
                GUIController.changeScene("/fxml/WaitingRoomScreen.fxml");
                waitingRoomController.updateLobbyView(lobby);
                return;
            }

            this.setPlayer(new User());
            GUIController.changeScene("/fxml/StartScreen.fxml");
        });
    }

    @Override
    public String toString() {
        return "@" + Integer.toHexString(hashCode());
    }

    @Override
    public void run() {
        System.out.println("Client " + this + " started");
        try {
            processServerConnection();
        } catch (EOFException e) {
            System.out.println("Connection terminated");
            disconnection = true;
        } catch (Exception e) {
            System.out.println("Server closed");
            disconnection = true;
        } finally {
            closeResources();
        }
    }

    private void processServerConnection() throws IOException, ClassNotFoundException, InterruptedException {
        while (!disconnection) {
            List<Object> streamObjects = readObjects(in);
            if (!streamObjects.isEmpty()) {
                // System.out.println(streamObjects.get(0));
                if (streamObjects.getFirst() == null) {
                    streamObjects.set(0, "CLOSE");
                }
                handleResponse(streamObjects);
            }
        }
    }

    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.out.println("Error while closing resources");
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
            case "UPDATEBOARD":
                updateBoard((Board) streamObjects.get(1));
                break;
            case "LAPILLUSPLACED":
                updateBoardPlaceLapillus((Board) streamObjects.get(1), (int) streamObjects.get(2));
                break;
            case "LAPILLUSMOVED":
                updateBoardMoveLapillus((Board) streamObjects.get(1), (int) streamObjects.get(2), (int) streamObjects.get(3));
                break;
            case "MESSAGE":
                this.lobby = (Lobby) streamObjects.get(1);
                if (this.getLobby().getScreen().equals("game"))
                    mainGameController.sendMessage(this.lobby.getChat().getLast());
                else
                    waitingRoomController.sendMessage(this.lobby.getChat().getLast());
                break;
            case "STARTGAME":
                startGame();
                break;
            case "ENDGAME":
                endGame((Lobby) streamObjects.get(1), (Board) streamObjects.get(2));
                break;
            case "DISABLEALL":
                disableAll();
                break;
            case "LEAVE":
                leave((Lobby) streamObjects.get(1));
                break;
            case "RESETLOAD":
                this.setPlayer(new User());
                break;
            case "STARTPINGING":
                new Thread(this::pong).start();
                break;
            case "STOPPINGING":
                quit();
                break;
        }
    }

    private void quit() {
        System.out.println("Client " + this + " stopped");
        if (pingTimer != null) {
            pingTimer.cancel();
            pingTimer.purge();
            pingTimer = null;
        }
    }

    @Override
    public void pong() {
        pingTimer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                if (ping) {
                    ping = false;
                    sendMessages("PONG");
                } else {
                    GUIApplication.showAlert("DISCONNECTED FROM THE SERVER");
                    disableAll();
                    disconnection = true;
                    quit();
                }
            }
        };
        pingTimer.scheduleAtFixedRate(task, 10000, 10000);
    }

    /**
     * Disables all GUI elements when a player is disconnected.
     */
    public void disableAll() {
        if (lobby == null || !lobby.getScreen().equals("game")) return;
        Platform.runLater(() -> {
            mainGameController.getCircularButtonContainer().setDisable(true);
            mainGameController.getSaveButton().setDisable(true);
            mainGameController.getBackButton().setDisable(true);
            mainGameController.getSurrenderButton().setDisable(true);

            mainGameController.setEscapeLabel("DISCONNECTED");
            mainGameController.setCenterTitleLabel("Connection with the server has been interrupted");
            Thread delayThread = bringToStartScreen();
            delayThread.start();
        });
    }

    private @NotNull Thread bringToStartScreen() {
        Thread delayThread = new Thread(() -> {
            try {
                Thread.sleep(10000);
                if (lobby == null) return;
                if (!lobby.getScreen().equals("start")) {
                    Platform.runLater(() -> GUIController.changeScene("/fxml/StartScreen.fxml"));
                    lobby = null;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Delayed thread interrupted: " + e.getMessage());
            }
        });
        delayThread.setDaemon(true);
        return delayThread;
    }

    public void leave(Lobby lobby) {
        if (lobby == null || !lobby.getScreen().equals("game")) return;
        Platform.runLater(() -> {
            mainGameController.getCircularButtonContainer().setDisable(true);
            mainGameController.getSaveButton().setDisable(true);
            mainGameController.getBackButton().setDisable(true);
            mainGameController.getSurrenderButton().setDisable(true);

            mainGameController.setEscapeLabel("YOU WIN");
            mainGameController.setCenterTitleLabel("Your opponent has left");
            Thread delayThread = bringToResultScreen(lobby);
            delayThread.start();
        });
    }

    private @NotNull Thread bringToResultScreen(Lobby lobbySurrender) {
        Thread delayThread = new Thread(() -> {
            try {
                Thread.sleep(5000);
                if (lobbySurrender == null) return;
                lobby = lobbySurrender;
                if (lobby.getScreen().equals("game")) {
                    lobby.reorderPlayersByScore();

                    lobby.setPlayers(this.getPlayer());

                    Platform.runLater(() -> GUIController.changeScene("/fxml/ResultScreen.fxml"));
                    lobby.setScreen("result");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Delayed thread interrupted: " + e.getMessage());
            }
        });
        delayThread.setDaemon(true);
        return delayThread;
    }

    @Override
    public void endGame(Lobby lobby, Board boardParam) {
        updateLobby(lobby);
        board = boardParam;
        Platform.runLater(() -> GUIController.changeScene("/fxml/ResultScreen.fxml"));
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
            mainGameController.turn(player);
            String squad = "with-pebble-" + getBoard().getLapilli().get(position).getColor();
            mainGameController.clearLapillusButtons();
            mainGameController.placeLapillus(position, squad);
        });
    }

    @Override
    public void updateBoardMoveLapillus(Board boardParam, int newPosition, int oldPosition) {
        board = boardParam;
        Platform.runLater(() -> {

            mainGameController.turn(player);
            String squad = "with-pebble-" + getBoard().getLapilli().get(newPosition).getColor();

            mainGameController.getLapilliButtons().get(oldPosition).getStyleClass().remove(squad);
            mainGameController.removeLapillus(oldPosition, squad);

            mainGameController.clearLapillusButtons();
            mainGameController.placeLapillus(newPosition, squad);
        });
    }

    /**
     * set gameAlreadyStarted
     * update player on client handler
     * change scene from waitingRoomScreen.fxml to gameScreen.fxml
     */
    public void startGame() {
        GUIController.changeScene("/fxml/GameScreen.fxml");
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
        if (lobby == null || lobby.getPlayers().isEmpty()) {
            this.lobby = new Lobby();
            player = new User();
            GUIController.changeScene("/fxml/StartScreen.fxml");
            return;
        }
        updateLobby(lobby);
        changeScene(lobby);
    }

    @Override
    public void updateLobby(Lobby lobbyParam) {
        this.lobby = lobbyParam;
        player = player();
    }

    private @NotNull User player() {
        ArrayList<User> players = lobby.getPlayers();
        for (User user : players) if (Client.player != null && user.getId() == Client.player.getId()) return user;

        User firstPlayer = players.get(0);

        if (this.lobby.playersWaiting()) {
            if (players.size() > 1)
                return players.get(1);
            else return player;
        } else {
            firstPlayer.setMaster(true);
            return firstPlayer;
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}