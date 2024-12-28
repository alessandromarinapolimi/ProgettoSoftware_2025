package it.polimi.progettosoftware.server;


import it.polimi.progettosoftware.server.model.Board;
import it.polimi.progettosoftware.server.model.Game;
import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.*;

import static it.polimi.progettosoftware.client.ClientGUI.getObjects;


public class ClientHandler implements Runnable {
    private final ObjectInputStream in;
    private final ObjectOutputStream out;
    private final Server server;
    private String fileName;
    private boolean pong;
    private boolean disconnection;
    private User player;
    private String mode;
    private String code;
    private Timer pingTimer;

    public ClientHandler(@NotNull Server server, @NotNull Socket socket) throws IOException {
        this.disconnection = false;
        this.server = server;
        this.pong = true;
        this.mode = "join";
        this.fileName = "autosave.json";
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
            handleException(e);
        } finally {
            closeResources();
        }
        System.out.println("Client " + this + " disconnected");
    }

    private void processClientConnection() throws Exception {
        while (!this.disconnection) {
            List<Object> streamObjects = readObjects(in);
            if (!streamObjects.isEmpty()) {
                System.out.println(streamObjects.get(0));
                if (streamObjects.get(0).toString() == null) {
                    streamObjects.set(0, "CLOSE");
                }
                handleServerResponse(streamObjects);
            }
        }
    }

    private void handleException(Exception e) {
        this.disconnection = true;
        try {
            if (this.server.getGameController(this.code) != null) {
                close(this.server.getGameController(this.code).getGame().getLobby());
            }
        } catch (IOException ex) {
            System.err.println("Error during cleanup: " + ex.getMessage());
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
            case "CREATELOBBY":
                createLobby((User) streamObjects.get(1));
                return;
            case "JOINLOBBY":
                joinLobby((User) streamObjects.get(1), (String) streamObjects.get(2));
                return;
            case "REMATCHLOBBY":
                rematchLobby();
                return;
            case "LOADLOBBY":
//                if (streamObjects.get(2) != null)
//                    this.mode = (String) streamObjects.get(2);
//                if (lobby.getPlayers().isEmpty())
//                    this.persistentMode = this.mode;
//                loadLobby(lobby, (String) streamObjects.get(1),
//                        streamObjects.size() > 3 ? (String) streamObjects.get(3) : ""
//                );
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
            case "SAVEGAME": // todo
                gameController.saveGame(true);
                break;
            case "LAPILLUSMOVED":
                lapillusMoved(lobby, (int) streamObjects.get(1), (int) streamObjects.get(2), gameController, board);
                break;
            case "LAPILLUSPLACED":
                lapillusPlaced(lobby, (int) streamObjects.get(1), gameController, board);
                break;
            case "ASKMODE":
                sendObjects("ASKMODERESPONSE", mode); // todo da rifare
                break;
            case "REMOVEPLAYERFROMLOBBY":
                removePlayerFromLobby(lobby);
                break;
            case "STARTGAME":
                startGame(gameController, lobby);
                break;
            case "DELETELOBBY":
                this.server.deleteController(this.code);
                break;


//            case "RESETLOBBY":
//                lobby.removeAllPlayers();
//                lobby.setIsInGame(false);
//                server.broadcastLobby("GAMECLOSED", this.code);
//                server.broadcastLobby("RESETLOBBY", this.code);
//                break;

//            case "STOPGAME":
//                stopGame(lobby, gameController);
//                break;

            case "CLOSE":
                close(lobby);
                break;
            default:
                break;
        }

    }

    private void quit() {
        if (pingTimer != null) {
            pingTimer.cancel();
            pingTimer.purge();   // Rimuove le task cancellate
            pingTimer = null;
        }
    }


    public @NotNull String generateRandomString() {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        java.util.Random random = new java.util.Random();

        while (true) {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < 5; i++) {
                int index = random.nextInt(alphabet.length());
                result.append(alphabet.charAt(index));
            }
            // todo usare getGameController()
            String currentCode = result.toString();
            // Verifica se il codice già esiste
            boolean codeExists = server.getLobbies().stream()
                    .anyMatch(lobby -> lobby.getCode().equals(currentCode));

            if (!codeExists) {
                return currentCode;
            }
        }
    }

    private void startGame(GameController gameController, @NotNull Lobby lobby) throws IOException {
        lobby.isInGame(true);
        lobby.isWaiting(false);

        if (Objects.equals(this.mode, "join")) {
            gameController.newGame();
        }
        Game game = gameController.getGame();
        lobby = game.getLobby();

        if (Objects.equals(this.mode, "load")) {
            gameController.loadGame(this.fileName);
            ArrayList<User> players = lobby.getPlayers();
            for (int userIndex = 0; userIndex < players.size(); userIndex++)
                players.get(userIndex).setUsername(this.server.getLoadUsernames().get(userIndex));
        }

        this.server.removeAllUsernames();

        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
        this.server.broadcastLobby("UPDATEBOARD", this.code, game.getBoard());
        this.server.broadcastLobby("STARTGAME", this.code, lobby.getCode());
    }

    private void stopGame(@NotNull Lobby lobby, @NotNull GameController gameController) {
        this.mode = "join";
        gameController.endGame();
        this.server.broadcastLobby("UPDATELOBBYGAMEENDED", this.code, lobby);
        // this.server.broadcastLobby("GOTORESULTSCREEN",this.code); // todo da rifare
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

    private void endGame(Lobby lobby, @NotNull GameController gameController) {
        this.mode = "join";
        gameController.endGame();
        this.server.broadcastLobby("ENDGAME", this.code, lobby, gameController.getGame().getBoard());
    }

    public void lapillusPlaced(Lobby lobby, int position, @NotNull GameController gameController, @NotNull Board board) {
        if (gameController.placeLapillus(position))
            return;

        this.server.broadcastLobby("LAPILLUSPLACED", this.code, board, position);
        passTurn(lobby, gameController);
    }

    public void lapillusMoved(Lobby lobby, int newPosition, int oldPosition, @NotNull GameController gameController, @NotNull Board board) {
        if (gameController.moveLapillus(newPosition, oldPosition))
            return;

        this.server.broadcastLobby("LAPILLUSMOVED", this.code, board, newPosition, oldPosition);
        passTurn(lobby, gameController);
    }

    /**
     * remove player from lobby
     * send player updated to the client
     * send lobby updated to all clients
     */
    public void removePlayerFromLobby(@NotNull Lobby lobby) {
        if (this.player.isMaster())
            this.player.setMaster(false);
        lobby.removePlayer(this.player);
        if (!lobby.getPlayers().isEmpty())
            lobby.getPlayers().get(0).setMaster(true);
        this.server.removeLoadUsername(this.player.getUsername());
        this.server.broadcastLobby("UPDATELOBBY", this.code, lobby);
    }

    private void createLobby(User player) throws IOException {
        this.player = player;
        this.code = generateRandomString();
        Lobby lobby = new Lobby(this.code);
        lobby.isWaiting(true);
        lobby.addPlayer(this.player);
        this.server.addController(lobby);
        System.out.println(lobby.getCode());// todo da togliere
        sendObjects("UPDATELOBBYCHANGESCENE", lobby);
    }

    public void joinLobby(User player, String code) {
        this.player = player;
        this.code = code;
        Lobby lobby = this.server.getLobby(code);
        if (lobby != null) {
            lobby.addPlayer(this.player);
            this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
        }
    }

    public void rematchLobby() throws Exception {
        Lobby lobby = this.server.getLobby(this.code);
        lobby.rematch();
        if (lobby.getRematch())
            startGame(this.server.getGameController(this.code), lobby);
    }

    public void loadLobby(Lobby lobby, String username, String fileName) {
        if (Objects.equals(this.mode, "load")) {
            mode = "load";
            this.fileName = fileName;
        }

        this.player = new User(username);
        addPlayerToLobbyAndNotifyAllClients(lobby);
    }

    /**
     * add player to lobby
     * send player updated to the client
     * send lobby updated to all clients
     */

    private void addPlayerToLobbyAndNotifyAllClients(@NotNull Lobby lobby) {
        if (lobby.getPLayersNumber() == 0) {
            this.player.setMaster(true);
            lobby.isWaiting(true);
        }
        // todo dovrebbe essere tolto sendObjects("UPDATEPLAYER", this.player);
        lobby.addPlayer(this.player);
        this.server.addLoadUsernames(this.player.getUsername());
        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE", this.code, lobby);
    }

    /**
     * check if client's username is valid
     */
    private boolean usernameTaken(String username, @NotNull ArrayList<User> players) {
        for (User player : players)
            if (username.equalsIgnoreCase(player.getUsername()))
                return true;
        return false;
    }

    //    public void readyToPlay(@NotNull Lobby lobby) throws IOException {
    //        lobby.setIsInGame(true);
    //        GameController gameController;
    //        if (Objects.equals(this.persistentMode, "join")) {
    //            lobby.resetPreGameEnded();
    //            server.setGameController(new GameController(lobby));
    //            gameController = server.getGameController();
    //            gameController.newGame();
    //        } else {
    //            server.setGameController(new GameController(this.fileName));
    //            gameController = server.getGameController();
    //        }
    //        Game game = gameController.getGame();
    //        Board board = game.getBoard();
    //        this.server.broadcastLobby("UPDATEBOARD",this.code, board);
    //        lobby = game.getLobby();
    //        ArrayList<User> players = lobby.getPlayers();
    //        if (Objects.equals(this.persistentMode, "load"))
    //            for (int userIndex = 0; userIndex < players.size(); userIndex++)
    //                players.get(userIndex).setUsername(this.server.getLoadUsernames().get(userIndex));
    //        this.server.removeAllUsernames();
    //        this.server.broadcastLobby("UPDATELOBBYCHANGESCENE",this.code, lobby);
    //        for (int i = 0; i < players.size(); i++)
    //            for (int j = 0; j < server.getClientList().size(); j++)
    //                if (players.get(i).equals(this.server.getClientList().get(j).player)) {
    //                    players.get(i).setPositionSpiedPlayerInLobby(i);
    //                    this.server.getClientList().get(j).sendObjects("UPDATEPLAYER", players.get(i));
    //                }
    //        this.server.broadcastLobby("STARTGAME",this.code, lobby.isInGame());
    //    }


    //    private @Nullable User updatePlayerFromLobby(User user, @NotNull ArrayList<User> players) {
    //        for (User lobbyPlayer : players)
    //            if (Objects.equals(user.getUsername(), lobbyPlayer.getUsername()))
    //                return lobbyPlayer;
    //        return null;
    //    }


    //    public void updateLobbyOnClientHandler(@NotNull Lobby lobby, ArrayList<User> players, GameCard terrainCard, @NotNull GameController gameController) {
    //        gameController.placeCard(terrainCard, terrainCard.getPosition());
    //        for (int i = 0; i < lobby.getNumOfPlayers(); i++)
    //            if (Objects.equals(players.get(i).getUsername(), this.player.getUsername())) {
    //                players.get(i).setCodex(this.player.getCodex());
    //                players.get(i).setHand(this.player.getHand());
    //                players.get(i).setScore(this.player.getScore());
    //                players.get(i).setTurnToken(this.player.getTurnToken());
    //                players.get(i).setStartTurnToken(this.player.getTurnStartToken());
    //            }
    //    }

    //    public void updatePlayerRequest(Board board, @NotNull GameController gameController) throws IOException {
    //        gameController.giveCardsToPlayers(board);
    //        gameController.giveTerrainToPlayers(board);
    //        sendObjects(this.player);
    //    }

    public void close(@NotNull Lobby lobby) throws IOException {
        ArrayList<User> players = lobby.getPlayers();
        this.disconnection = true;
        this.server.getClientList().remove(this);
        this.server.broadcastLobby("DISABLEALL", this.code, this.player.getUsername());
        if (!players.isEmpty() && players.contains(this.player)) {
            removePlayerFromLobby(lobby);
            if (lobby.getPLayersNumber() == 0) {
                lobby.isInGame(false);
                lobby.isWaiting(false);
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