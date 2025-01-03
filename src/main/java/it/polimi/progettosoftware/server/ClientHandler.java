package it.polimi.progettosoftware.server;


import it.polimi.progettosoftware.server.model.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import static it.polimi.progettosoftware.client.ClientGUI.getObjects;

public class ClientHandler implements Runnable {
    private final ObjectInputStream in;
    private final ObjectOutputStream out;
    private final Server server;
    private boolean pong;
    private boolean disconnection;
    private User player;
    private String code;
    private Timer pingTimer;

    public ClientHandler(@NotNull Server server, @NotNull Socket socket) throws IOException {
        this.disconnection = false;
        this.server = server;
        this.pong = true;
        this.in = new ObjectInputStream(socket.getInputStream());
        this.out = new ObjectOutputStream(socket.getOutputStream());
    }

    @Override
    public String toString() {
        return "@" + Integer.toHexString(hashCode());
    }

    @Override
    public void run() {
        System.out.println("Client " + this + " connected");
        try {
            processClientConnection();
        } catch (Exception e) {
            handleException();
        } finally {
            closeResources();
        }
        this.server.removeClient(this);
        System.out.println("Client " + this + " disconnected");
    }

    private void processClientConnection() throws Exception {
        while (!this.disconnection) {
            List<Object> streamObjects = readObjects(in);
            if (!streamObjects.isEmpty()) {
                // System.out.println(streamObjects.get(0));
                if (streamObjects.getFirst().toString() == null) {
                    streamObjects.set(0, "CLOSE");
                }
                handleServerResponse(streamObjects);
            }
        }
    }

    private void handleException() {
        this.disconnection = true;
        try {
            if (this.server.getGameController(this.code) != null)
                close(this.server.getGameController(this.code).getGame().getLobby());
        } catch (IOException e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
    }

    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
        } catch (IOException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }

    private void handleServerResponse(@NotNull List<Object> streamObjects) throws Exception {
        String request = streamObjects.get(0).toString();

        switch (request) {
            case "PONG":
                Thread.sleep(100);
                sendObjects("PONGRESPONSE");
                return;
            case "PINGRESPONSE":
                this.pong = true;
                return;
            case "QUICKPLAY":
                quickPlay((User) streamObjects.get(1));
                return;
            case "REMATCHLOBBY":
                rematchLobby();
                return;
            case "CREATELOBBY":
                createLobby((User) streamObjects.get(1));
                return;
            case "JOINNEWLOBBY":
                joinNewLobby((String) streamObjects.get(1), (String) streamObjects.get(2));
                return;
            case "LOADLOBBY":
                loadLobby((String) streamObjects.get(1));
                return;
            case "JOINLOADLOBBY":
                joinLoadLobby((String) streamObjects.get(1));
                return;
            case "CONNECTION":
                new Thread(this::ping).start();
                sendObjects("STARTPINGING");
                return;
            case "QUIT":
                quit();
                sendObjects("STOPPINGING");
                return;
        }

        GameController gameController = this.server.getGameController(this.code);
        Game game = gameController.getGame();
        Board board = game.getBoard();
        Lobby lobby = game.getLobby();

        switch (request) {
            case "SAVEGAME":
                gameController.saveGame();
                break;
            case "LAPILLUSMOVED":
                lapillusMoved(lobby, (int) streamObjects.get(1), (int) streamObjects.get(2), gameController, board);
                break;
            case "LAPILLUSPLACED":
                lapillusPlaced(lobby, (int) streamObjects.get(1), gameController, board);
                break;
            case "REMOVEPLAYERFROMLOBBY":
                removePlayerFromLobby(lobby);
                break;
            case "CHAT":
                lobby.newMessage((Message) streamObjects.get(1));
                this.server.broadcastLobby("MESSAGE", this.code, lobby);
                break;
            case "STARTNEWGAME":
                startNewGame(gameController, lobby);
                break;
            case "SURRENDER":
                surrender(gameController, lobby, (User) streamObjects.get(1));
                break;
            case "CLOSE":
                close(lobby);
                break;
            case "STARTLOADGAME":
                startGame(gameController, lobby);
                break;
            case "LOADQUIT":
                loadQuit(this.server.getLobby(this.code), (boolean) streamObjects.get(1));
                break;
        }
    }

    private void surrender(@NotNull GameController gameController, @NotNull Lobby lobby, User user) {
        lobby.playerSurrender(user);
        endGame(lobby, gameController);
    }


    private void loadQuit(@NotNull Lobby lobby, boolean deleteLobby) {
        String code = this.code;
        this.code = "";

        if (deleteLobby) {
            lobby = null;
            this.player = new User();
            this.server.deleteController(code);
            sendObjects("RESETLOAD");
        } else
            lobby.playerLeaveWaiting();

        this.server.broadcastLobby("RESETLOAD", code);
        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", code, lobby);
    }

    /**
     * remove player from lobby
     * send player updated to the client
     * send lobby updated to all clients
     */
    public void removePlayerFromLobby(@NotNull Lobby lobby) {
        User player = this.player;
        String code = this.code;
        int playerIndex = lobby.removePlayerScore(player.getId());

        Lobby lobbySurrender = lobby.deepCopy();
        lobby.removePlayer(playerIndex);
        lobby.playerLeaveWaiting();

        if (!lobby.getPlayers().isEmpty()) lobby.getPlayers().getFirst().setMaster(true);
        else this.server.deleteController(code);

        this.player = new User();
        this.code = "";

        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", code, lobby);

        if (lobby.getScreen().equals("game")) {
            lobby.setScreen("result");
            this.server.broadcastLobby("LEAVE", code, lobbySurrender);
        }
    }

    public void joinNewLobby(String username, String code) {
        Lobby lobby = this.server.getLobby(code);
        if (lobby == null || lobby.getMode().equals("load")) return;
        this.code = lobby.getCode();
        this.player = new User(username, lobby.newId());
        lobby.playerJoinWaiting();
        lobby.addPlayer(this.player);
        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
    }

    private void joinLoadLobby(String code) {
        Lobby lobby = this.server.getLobby(code);
        if (lobby == null || lobby.getMode().equals("new") || lobby.playersWaiting()) return;

        this.code = lobby.getCode();
        this.player = lobby.getPlayers().get(1);
        lobby.playerJoinWaiting();
        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
    }

    private @NotNull Lobby createNewLobby(String lobbyCode) {
        Lobby lobby;
        lobby = new Lobby(lobbyCode);
        lobby.isWaiting(true);
        lobby.firstPlayerWaiting();
        lobby.setScreen("waiting");
        return lobby;
    }

    private void quickPlay(User player) throws IOException {
        Lobby lobby = this.server.getFreeLobby();

        if (lobby == null) {
            lobby = createNewLobby(createLobbyCode());

            player.setMaster(true);
            this.server.addController(lobby);
            player.setId(0);
        } else {
            player.setId(lobby.newId());
            lobby.playerJoinWaiting();
        }

        lobby.addPlayer(player);
        this.code = lobby.getCode();
        this.player = player;

        sendObjects("UPDATELOBBYCHANGESCENE", lobby);
        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
    }

    private void createLobby(User player) throws IOException {
        this.player = player;
        this.code = "HOSTED" + createLobbyCode();

        Lobby lobby = createNewLobby(this.code);
        lobby.addPlayer(this.player);
        this.server.addController(lobby);

        sendObjects("UPDATELOBBYCHANGESCENE", lobby);
    }

    private void loadLobby(String fileName) throws IOException {
        GameController gameController = new GameController(fileName);
        this.code = createLobbyCode(gameController.getCode());
        gameController.setCode(this.code);
        this.server.addController(gameController);

        Lobby lobby = gameController.getGame().getLobby();
        lobby.firstPlayerWaiting();
        lobby.setMode("load");
        lobby.isWaiting(true);
        lobby.setScreen("waiting");

        this.player = lobby.getPlayers().getFirst();

        sendObjects("UPDATELOBBYCHANGESCENE", lobby);
    }

    private void quit() {
        if (pingTimer != null) {
            pingTimer.cancel();
            pingTimer.purge();
            pingTimer = null;
        }
    }

    public @NotNull String createLobbyCode(String code) {
        if (server.getLobbies().stream().anyMatch(lobby -> lobby.getCode().equals(code)))
            return createLobbyCode();
        return code;
    }

    public @NotNull String createLobbyCode() {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        java.util.Random random = new java.util.Random();

        while (true) {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < 5; i++) {
                int index = random.nextInt(alphabet.length());
                result.append(alphabet.charAt(index));
            }
            String currentCode = result.toString();

            boolean codeExists = server.getLobbies().stream()
                    .anyMatch(lobby -> lobby.getCode().equals(currentCode));

            if (!codeExists) {
                return currentCode;
            }
        }
    }

    private void startNewGame(@NotNull GameController gameController, @NotNull Lobby lobby) throws IOException {
        lobby.resetChat();
        gameController.newGame();
        startGame(gameController, lobby);
    }

    private void startGame(@NotNull GameController gameController, @NotNull Lobby lobby) {
        lobby.isWaiting(false);

        lobby.resetPlayersWaiting();

        Game game = gameController.getGame();
        lobby = game.getLobby();
        lobby.setScreen("game");

        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
        this.server.broadcastLobby("UPDATEBOARD", this.code, game.getBoard());
        this.server.broadcastLobby("STARTGAME", this.code, lobby.getCode());
    }

    /**
     * set pong=false and ping client to verify that is still connected
     */
    public void ping() {
        pingTimer = new Timer();
        ClientHandler handler = this;
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                if (!server.getClientList().contains(handler)) {
                    disconnection = true;
                    quit();
                    return;
                }
                if (pong) {
                    pong = false;
                    sendObjects("PING");
                } else {
                    disconnection = true;
                    quit();
                }
            }
        };
        pingTimer.scheduleAtFixedRate(task, 10000, 10000);
    }

    private void passTurn(Lobby lobby, @NotNull GameController gameController) {
        if (gameController.isEnded()) {
            endGame(lobby, gameController);
            return;
        }
        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
    }

    private void endGame(@NotNull Lobby lobby, @NotNull GameController gameController) {
        gameController.endGame();
        lobby.setScreen("result");
        this.server.broadcastLobby("ENDGAME", this.code, lobby, gameController.getGame().getBoard());
    }

    public void lapillusPlaced(Lobby lobby, int position, @NotNull GameController gameController, @NotNull Board board) {
        if (gameController.placeLapillus(position))
            return;

        passTurn(lobby, gameController);
        this.server.broadcastLobby("LAPILLUSPLACED", this.code, board, position);
    }

    public void lapillusMoved(Lobby lobby, int newPosition, int oldPosition, @NotNull GameController gameController, @NotNull Board board) {
        if (gameController.moveLapillus(newPosition, oldPosition))
            return;

        passTurn(lobby, gameController);
        this.server.broadcastLobby("LAPILLUSMOVED", this.code, board, newPosition, oldPosition);
    }


    public void rematchLobby() throws Exception {
        Lobby lobby = this.server.getLobby(this.code);
        if (lobby.getPlayers().size() < 2) return;
        lobby.rematch();
        if (lobby.getRematch()) startNewGame(this.server.getGameController(this.code), lobby);
    }


    public void close(@NotNull Lobby lobby) throws IOException {
        ArrayList<User> players = lobby.getPlayers();
        this.disconnection = true;
        this.server.getClientList().remove(this);
        this.server.broadcastLobby("DISABLEALL", this.code);
        if (!players.isEmpty() && players.contains(this.player)) {
            removePlayerFromLobby(lobby);
            if (lobby.getPlayersNumber() == 0) {
                lobby.isWaiting(false);

                this.server.deleteController(this.code);
            }
        }
    }

    public void sendObjects(Object @NotNull ... objects) {
        try {
            for (Object obj : objects) {
                out.writeUnshared(obj);
                out.flush();
            }
            out.writeObject(null);
            out.reset();
            out.flush();
        } catch (IOException e) {
            System.out.println("Connection with client " + this + " failed");
        }
    }

    public @NotNull List<Object> readObjects(@NotNull ObjectInputStream in) throws IOException, ClassNotFoundException {
        return getObjects(in);
    }

    public String getCode() {
        return this.code;
    }
}