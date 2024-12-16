package it.polimi.progettosoftware.server;


import it.polimi.progettosoftware.server.model.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.*;

import static it.polimi.progettosoftware.client.ClientGUI.getObjects;


@SuppressWarnings("SpellCheckingInspection")
public class ClientHandler implements Runnable {
    private final ObjectInputStream in;
    private final ObjectOutputStream out;
    private final Server server;
    private final String fileName;
    private boolean pong;
    private boolean disconnection;
    private User player;
    private String mode;
    private String persistentMode;

    public ClientHandler(@NotNull Server server, @NotNull Socket socket) throws IOException {
        this.disconnection = false;
        this.server = server;
        this.pong = true;
        this.persistentMode = "join";
        this.fileName = "autosave.json";
        this.in = new ObjectInputStream(socket.getInputStream());
        this.out = new ObjectOutputStream(socket.getOutputStream());
    }

    @Override
    public void run() {
        System.out.println("Client connected");
        while (!this.disconnection) {
            try {
                List<Object> streamObjects = readObjects(in);
                if (!streamObjects.isEmpty()) {
                    System.out.println(streamObjects.get(0));
                    if (streamObjects.get(0).toString() == null)
                        streamObjects.set(0, "CLOSE");
                    handleServerResponse(streamObjects);
                }
            } catch (IOException | ClassNotFoundException e) {
                this.disconnection = true;
                try {
                    close(server.getGameController().getGame().getLobby());
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        try {
            in.close();
            out.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleServerResponse(@NotNull List<Object> streamObjects) throws Exception {
        GameController gameController = this.server.getGameController();
        Game game = gameController.getGame();
        Board board = game.getBoard();
        Lobby lobby = game.getLobby();
        ArrayList<User> players = lobby.getPlayers();
        switch (streamObjects.get(0).toString()) {
            case "CONNECTION":
                connection(lobby);
                break;
            case "PONG":
                sendObjects("PINGRESPONSE");
                break;
            case "PONGRESPONSE":
                this.pong = true;
                break;
            case "ASKIFEMPTYLOBBY":
                if (!lobby.isInGame())
                    this.server.broadcast("RESPONSELOBBYEMPTY", lobby.getNumOfPlayers() > 0);
                else
                    sendObjects("RESPONSELOBBYEMPTY", lobby.getNumOfPlayers() > 0);
                break;
            case "UPDATEPLAYERREQUEST":
                //   updatePlayerRequest((Board) streamObjects.get(1), gameController);
                break;
            case "UPDATEPLAYERONCLIENTHANDLER":
                this.player = (User) streamObjects.get(1);
                break;
            case "UPDATELOBBYONCLIENTHANDLER":
                //   updateLobbyOnClientHandler(lobby, players, (GameCard) streamObjects.get(1), gameController);
                this.server.broadcast("UPDATELOBBY", lobby);
                break;
            case "UPDATELOBBYREQUEST":
                this.server.broadcast("UPDATELOBBY", lobby);
                break;
            case "ASKMODE":
                sendObjects("ASKMODERESPONSE", persistentMode);
                break;
            case "JOINLOBBY":
                if (streamObjects.get(2) != null)
                    this.mode = (String) streamObjects.get(2);
                if (lobby.getPlayers().isEmpty())
                    this.persistentMode = this.mode;
                joinLobby(lobby, lobby.getPlayers(), (String) streamObjects.get(1), streamObjects.get(3));
                break;
            case "REMOVEPLAYERFROMLOBBY":
                removePlayerFromLobby(lobby);
                break;
            case "READYTOPLAY":
                readyToPlay(lobby);
                break;
            case "TURNREQUEST":
                //  sendObjects("STARTTURN", gameController.getCurrentPlayer().getUsername(), game.isEnding());
                break;
            case "LAPILLUSPLACED":
                lapillusPlaced(lobby, players, (Lapillus) streamObjects.get(1), (int) streamObjects.get(2), gameController, board);
                break;
            case "LAPILLUSMOVED":
                lapillusMoved(lobby, players, (int) streamObjects.get(1), (int) streamObjects.get(2), gameController, board);
                break;
            case "SAVEGAME":
                gameController.saveGame(true);
                break;
            case "RESETLOBBY":
                lobby.removeAllPlayers();
                lobby.setIsInGame(false);
                server.broadcast("GAMECLOSED");
                server.broadcast("RESETLOBBY");
                server.broadcast("RESPONSELOBBYEMPTY", lobby.getNumOfPlayers() > 0);
                break;
            case "QUIT":
                quit(lobby, (User) streamObjects.get(1));
                break;
            case "STOPGAME":
                stopGame(lobby, gameController);
                break;
            case "STOPEXECUTIONREQUEST":
                sendObjects("STOPEXECUTION");
                break;
            case "CLOSE":
                close(lobby);
                break;
            default:
                break;
        }
    }

    private void readyToPlay(@NotNull Lobby lobby) throws IOException {
        lobby.setIsInGame(true);
        GameController gameController;
        if (Objects.equals(this.persistentMode, "join")) {
            lobby.resetPreGameEnded();
            server.setGameController(new GameController(lobby));
            gameController = server.getGameController();
            gameController.newGame();
        } else {
            server.setGameController(new GameController(this.fileName));
            gameController = server.getGameController();
        }
        Game game = gameController.getGame();
        Board board = game.getBoard();
        this.server.broadcast("UPDATEBOARD", board);
        lobby = game.getLobby();
        ArrayList<User> players = lobby.getPlayers();
        if (Objects.equals(this.persistentMode, "load"))
            for (int userIndex = 0; userIndex < players.size(); userIndex++)
                players.get(userIndex).setUsername(this.server.getLoadUsernames().get(userIndex));
        this.server.removeAllUsernames();
        this.server.broadcast("UPDATELOBBY", lobby);
//        for (int i = 0; i < players.size(); i++)
//            for (int j = 0; j < server.getClientList().size(); j++)
//                if (players.get(i).equals(this.server.getClientList().get(j).player)) {
//                    players.get(i).setPositionSpiedPlayerInLobby(i);
//                    this.server.getClientList().get(j).sendObjects("UPDATEPLAYER", players.get(i));
//                }
        this.server.broadcast("STARTGAME", lobby.isInGame());
    }

    private void stopGame(@NotNull Lobby lobby, @NotNull GameController gameController) {
        this.persistentMode = "join";
        lobby.resetPreGameEnded();
        gameController.endGame();
        this.server.broadcast("UPDATELOBBY", lobby);
        this.server.broadcast("GOTORESULTSCREEN");
    }

    private void quit(@NotNull Lobby lobby, User user) throws IOException {
        lobby.removePlayerFromLobby(user);
        if (lobby.getNumOfPlayers() == 0) {
            lobby.setIsInGame(false);
            lobby.setWaiting(false);
        }
        this.server.broadcast("FINALUPDATELOBBY", lobby);
        sendObjects("GOBACKTOSTARTSCREEN");
        this.server.broadcast("RESPONSELOBBYEMPTY", lobby.getNumOfPlayers() > 0);
    }

    /**
     * start ping session
     * send game status updated to all clients
     * send lobby updated to all clients
     */
    public void connection(Lobby lobby) throws IOException {
        sendObjects("UPDATELOBBY", lobby);
        new Thread(this::ping).start();
        sendObjects("STARTPING");
    }

    /**
     * set pong=false and ping it.polimi.ingsw.client to verify that is still connected
     */
    @SuppressWarnings("BusyWait")
    public void ping() {
        Timer timer = new Timer();
        ClientHandler handler = this;
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                if (server.getClientList().contains(handler)) {
                    if (pong) {
                        pong = false;
                        try {
                            sendObjects("PING");
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        System.out.println("Client disconnected");
                        disconnection = true;
                        timer.cancel();
                    }
                } else {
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

    public void endGame(@NotNull GameController gameController, Lobby lobby) {
        this.persistentMode = "join";
        this.server.broadcast("ENDGAME");
        gameController.endGame();
        this.server.broadcast("UPDATELOBBY", lobby);
        this.server.broadcast("GOTORESULTSCREEN");
    }

    // TODO
    public void lapillusPlaced(Lobby lobby, ArrayList<User> players, Lapillus handCardSelected, int position, @NotNull GameController gameController, @NotNull Board board) throws IOException {
        gameController.placeLapillus(position);


        //  this.player = updatePlayerFromLobby(this.player, players);

        sendObjects("UPDATEPLAYER", this.player);
        this.server.broadcast("UPDATELOBBY", lobby);

        //TODO forse "PASSTURN"? endGame

    }

    // TODO
    // aveva GameCard handCardSelected, controllarlo
    public void lapillusMoved(Lobby lobby, ArrayList<User> players, int newPosition, int oldPosition, @NotNull GameController gameController, @NotNull Board board) throws IOException {
        gameController.moveLapillus(newPosition, oldPosition);


        //   this.player = updatePlayerFromLobby(this.player, players);

        sendObjects("UPDATEPLAYER", this.player);
        this.server.broadcast("UPDATELOBBY", lobby);
        //TODO forse "PASSTURN"? endGame
    }


    /**
     * remove player from lobby
     * send player updated to the client
     * send lobby updated to all clients
     */
    public void removePlayerFromLobby(Lobby lobby) throws IOException {
        if (this.player.isMaster()) {
            lobby.removeAllPlayers();
            this.server.removeAllUsernames();
            this.server.broadcast("LOBBYCLOSED");
        } else {
            lobby.removePlayerFromLobby(this.player);
            this.server.removeLoadUsername(this.player.getUsername());
        }
        this.server.broadcast("UPDATELOBBY", lobby);
        this.player.setMaster(false);
        if (this.server.getClientList().contains(this))
            sendObjects("UPDATEPLAYER", this.player);
    }


    public void joinLobby(Lobby lobby, ArrayList<User> players, String username, Object thirdObject) throws Exception {
        //      int lobbySize = 2;
        //        if (Objects.equals(this.mode, "load")) {
        //            persistentMode = "load";
        //            assert thirdObject instanceof String;
        //            this.fileName = (String) thirdObject;
        //            lobbySize = lobbyTracker(this.fileName).getNumOfPlayers();
        //        }
        this.player = new User(username);
        addPlayerToLobbyAndNotifyAllClients(lobby, players);
    }

    //    private Lobby lobbyTracker(String fileName) {
    //        GameController gameController = new GameController(fileName);
    //        return gameController.getGame().getLobby();
    //    }

    /**
     * add player to lobby
     * send player updated to the client
     * send lobby updated to all clients
     */

    private void addPlayerToLobbyAndNotifyAllClients(@NotNull Lobby lobby, ArrayList<User> players) throws Exception {
        if (lobby.getNumOfPlayers() == 0) {
            this.player.setMaster(true);
            lobby.setMaster(players.indexOf(this.player));
            lobby.setWaiting(true);
            this.server.broadcast("RESPONSELOBBYEMPTY", true);
        }
        sendObjects("UPDATEPLAYER", this.player);
        lobby.addPlayerToLobby(this.player);
        this.server.addLoadUsernames(this.player.getUsername());
        this.server.broadcast("UPDATELOBBY", lobby);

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
    //        this.server.broadcast("UPDATEBOARD", board);
    //        lobby = game.getLobby();
    //        ArrayList<User> players = lobby.getPlayers();
    //        if (Objects.equals(this.persistentMode, "load"))
    //            for (int userIndex = 0; userIndex < players.size(); userIndex++)
    //                players.get(userIndex).setUsername(this.server.getLoadUsernames().get(userIndex));
    //        this.server.removeAllUsernames();
    //        this.server.broadcast("UPDATELOBBY", lobby);
    //        for (int i = 0; i < players.size(); i++)
    //            for (int j = 0; j < server.getClientList().size(); j++)
    //                if (players.get(i).equals(this.server.getClientList().get(j).player)) {
    //                    players.get(i).setPositionSpiedPlayerInLobby(i);
    //                    this.server.getClientList().get(j).sendObjects("UPDATEPLAYER", players.get(i));
    //                }
    //        this.server.broadcast("STARTGAME", lobby.isInGame());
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
        if (players.contains(this.player))
            this.server.broadcast("DISABLEALL", this.player.getUsername());
        if (!players.isEmpty() && players.contains(this.player)) {
            removePlayerFromLobby(lobby);
            if (lobby.getNumOfPlayers() == 0) {
                lobby.setIsInGame(false);
                lobby.setWaiting(false);
            }
        }
    }

    public void sendObjects(Object @NotNull ... objects) throws IOException {
        for (Object obj : objects) {
            out.writeUnshared(obj);
            out.flush();
        }
        out.writeObject(null);
        out.reset();
        out.flush();
    }

    public @NotNull List<Object> readObjects(@NotNull ObjectInputStream in) throws IOException, ClassNotFoundException {
        return getObjects(in);
    }
}