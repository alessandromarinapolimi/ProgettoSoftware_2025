package it.polimi.progettosoftware.client;


import it.polimi.progettosoftware.client.view.GUI.*;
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
        conn = new ConnectionUtil();
        conn.setHost(ipAddress);
        Socket socket = new Socket(conn.host, conn.port);
        ClientGUI client = new ClientGUI(socket);
        client.sendMessages("CONNECTION");
        Thread thread = new Thread(client);
        thread.start();
        GUIApplication.setClient(client);
        GUIApplication.main(args);
    }

    public void run() {
        System.out.println("Client started");
        while (!disconnection) {
            try {
                List<Object> streamObjects = readObjects(in);
                if (!streamObjects.isEmpty()) {
                    if (streamObjects.stream().findFirst().toString() == null)
                        streamObjects.set(0, "CLOSE");
                    handleResponse(streamObjects);
                }
                if (disconnection)
                    break;
            } catch (EOFException e) {
                disconnection = true;
                throw new RuntimeException(e);
            } catch (ClassNotFoundException | IOException e) {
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
    public void handleResponse(@NotNull List<Object> streamObjects) {
        switch (streamObjects.stream().findFirst().toString()) {
            case "STARTPING":
                new Thread(this::pong).start();
                break;
            case "PING":
                sendMessages("PONGRESPONSE");
                break;
            case "PINGRESPONSE":
                this.ping = true;
                break;
            case "RESPONSELOBBYEMPTY":
                responseLobbyEmpty((boolean) streamObjects.get(1));
                break;
            case "UPDATEBOARD":
                if (lobby.getPlayers().contains(player))
                    updateBoard((Board) streamObjects.get(1));
                break;
            case "UPDATELOBBY":
                updateLobbyChangeScene((Lobby) streamObjects.get(1));
                break;
            case "FINALUPDATELOBBY":
                updateLobby((Lobby) streamObjects.get(1));
                break;
            case "UPDATEPLAYER":
                updatePlayer((User) streamObjects.get(1));
                break;
            case "UPDATEPLAYERFROMLOBBY":
                if (lobby.getPlayers().contains(player))
                    updatePlayerFromLobby((Lobby) streamObjects.get(1));
                break;
            case "ASKMODERESPONSE":
                persistentMode = (String) streamObjects.get(1);
                break;
            case "SHOWALERT":
                showAlert((String) streamObjects.get(1));
                break;
            case "LOBBYCLOSED":
                showLobbyClosed();
                break;
            case "STARTGAME":
//                if (lobby.getPlayers().contains(player)) {
//                    player.setGameClosed(false);
                startGame();
                //  }
                break;
            case "STARTTURN":
                if (lobby.getPlayers().contains(player))
                    startTurn((String) streamObjects.get(1), (boolean) streamObjects.get(2));
                break;
            case "ENDGAME":
                if (lobby.getPlayers().contains(player))
                    endGame();
                break;
            case "RESETLOBBY":
                lobby.removeAllPlayers();
                lobby.setIsInGame(false);
                break;
            case "GAMECLOSED":
                //   if (lobby.getPlayers().contains(player))
                //      player.setGameClosed(true);
                break;
            case "DISABLEALL":
                String username = (String) streamObjects.get(1);
                if (lobby.getPlayers().contains(player))
                    if (mainGameController != null)
                        disableAll(username, false);
                break;
            case "GOTORESULTSCREEN":
                if (lobby.getPlayers().contains(player))
                    goToResultScreen();
                break;
            case "GOBACKTOSTARTSCREEN":
                GUIController.changeScene("/fxml/StartScreen.fxml", GUIController.stage, "/css/MainGameScreen.css");
                break;
            case "STOPEXECUTION":
                sendMessages("CLOSE");
                this.disconnection = true;
                break;
            default:
                break;
        }
    }

    @SuppressWarnings("BusyWait")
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
        timer.scheduleAtFixedRate(task, 1000, 10000);
        while (!disconnection) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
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
    public void endGame() {
        Platform.runLater(() -> {
//            mainGameController.guideLabel.setText("CALCULATING OBJECTIVE POINTS...");
//            mainGameController.handPane.setDisable(true);
        });
    }

    @Override
    public void goToResultScreen() {
        GUIApplication.setClient(this);
        if (mainGameController != null)
            Platform.runLater(() -> {
//                mainGameController.saveGameButton.setDisable(true);
//                mainGameController.quitGameButton.setDisable(true);
//                mainGameController.guideLabel.setText("GAME ENDED");
//                mainGameController.confirmButton.setText("go to result screen");
//                mainGameController.confirmButton.setDisable(false);
//                mainGameController.confirmButton.setVisible(true);
//                mainGameController.handPane.setDisable(true);
//                mainGameController.drawDecksPane.setDisable(true);
            });
    }


    /**
     * update board with the board sent by the client handler
     */
    @Override
    public void updateBoard(Board boardParam) {
        board = boardParam;
        if (mainGameController != null) {
            Platform.runLater(() -> {
//            mainGameController.flippedCardsPreparation();
//            mainGameController.deckPreparation();
            });
        }
    }

    /**
     * update player with the player sent by client handler
     */
    @Override
    public void updatePlayer(User playerParam) {
        player = playerParam;

        if (mainGameController != null && lobby.isInGame())
            Platform.runLater(() -> {
//           mainGameController.handPlayerPreparation();
            });

    }

    public void startTurn(String currentPlayerUsername, boolean isEnding) {
//        mainGameController.saveGameButton.setDisable(false);
//        if (Objects.equals(player.getUsername(), currentPlayerUsername))
//            mainGameController.myTurn(isEnding);
//        else
//            mainGameController.waitYourTurn(currentPlayerUsername);
    }

    /**
     * change start screen menu based on server response about if lobby is empty or not
     */
    public void responseLobbyEmpty(boolean lobbyAlreadyExists) {
        Platform.runLater(() -> {
//            if (startScreenController != null) {
//                startScreenController.numberOfPlayers.setVisible(!lobbyAlreadyExists);
//                startScreenController.newGameButton.setVisible(!lobbyAlreadyExists);
//                startScreenController.loadGameButton.setVisible(!lobbyAlreadyExists);
//                startScreenController.joinGameButton.setVisible(lobbyAlreadyExists);
//                startScreenController.joinGameButton.setText(lobbyAlreadyExists ? "Join Game" : " ");
//            }
        });
    }

    /**
     * set gameAlreadyStarted
     * update player on client handler
     * change scene from waitingRoomScreen.fxml to gameScreen.fxml
     */
    public void startGame() {
        if (lobby.getPlayers().contains(player)) {
            sendMessages("UPDATEPLAYERONCLIENTHANDLER", player);
            GUIController.changeScene("/fxml/GameScreen.fxml.fxml", GUIController.stage, "/css/MainGameScreen.css");
        }
    }


    /**
     * show alert into GUI
     */
    public void showAlert(String alert) {
        if (!(Objects.equals(alert, "a lobby has just been created") && player.isMaster()))
            GUIApplication.showAlert(alert);
    }

    public void setStartScreenController(StartScreenController controllerParam) {
        startScreenController = controllerParam;
    }

    public void setWaitingRoomController(WaitingRoomScreenController controllerParam) {
        waitingRoomController = controllerParam;
    }

    public void setMainGameController(GameScreenController controllerParam) {
        mainGameController = controllerParam;
    }

    public void setResultScreenController(ResultScreenController resultScreenController) {
        this.resultScreenController = resultScreenController;
    }

    /**
     * Updates the lobby and changes the scene if necessary.
     *
     * @param lobby the updated lobby
     */
    @Override
    public void updateLobbyChangeScene(Lobby lobby) {
        updateLobby(lobby);
        Platform.runLater(() -> {
//            if (waitingRoomController.playerOneNameLabel != null) {
//                waitingRoomController.setWaitingRoomLabelText();
//                if (Objects.equals(persistentMode, "join"))
//                    waitingRoomController.startGameButton.setDisable(lobby.getNumOfPlayers() <= 1);
//                else
//                    waitingRoomController.startGameButton.setDisable(lobby.getNumOfPlayers() < lobby.getLobbySize());
//            }
//            if (mainGameController != null && lobby.getPlayers().contains(player)) {
//                mainGameController.addPointsToPlayer();
//                boolean go = true;
//                for (User user : lobby.getPlayers())
//                    if (user.getHand().size() < 3) {
//                        go = false;
//                        break;
//                    }
//                if (go)
//                    mainGameController.backCardsPreparation();
//
//                int positionSpiedPlayerInLobby = player.getPositionSpiedPlayerInLobby();
//                User spiedPlayer = lobby.getPlayers().get(positionSpiedPlayerInLobby);
//                if (!Objects.equals(spiedPlayer.getUsername(), player.getUsername())) {
//                    for (User user : lobby.getPlayers()) {
//                        if (spiedPlayer.equals(user))
//                            player.setSpiedPlayer(user);
//                    }
//                    mainGameController.gameScreenPane.getChildren().clear();
//                    mainGameController.drawCodexNaturalis(player.getSpiedPlayer().getCodex());
//                    mainGameController.handPane.setDisable(true);
//                } else if (lobby.isPreGameEnded())
//                    if (player.getTurnStartToken() && player.getHand().size() >= 3)
//                        mainGameController.handPane.setDisable(false);
//            }
//
        });
    }

    @Override
    public void updateLobby(Lobby lobbyParam) {
        lobby = lobbyParam;
        GUIApplication.setClient(this);
    }

    public void showLobbyClosed() {
        Platform.runLater(() -> {
            if (waitingRoomController != null) {
//            if (waitingRoomController.lobbyClosedLabel != null) {
//                waitingRoomController.lobbyClosedLabel.setVisible(true);
//                waitingRoomController.waitingRoomVBox.setVisible(false);
//            }
            }
        });
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

}