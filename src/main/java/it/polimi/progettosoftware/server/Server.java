package it.polimi.progettosoftware.server;


import it.polimi.progettosoftware.server.model.Lobby;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Objects;

public class Server implements Runnable {
    private static ArrayList<ClientHandler> clientList;
    private static ArrayList<String> loadUsernames;
    private final ArrayList<Lobby> lobbies;
    private final ArrayList<GameController> gameControllers;

    public Server() {
        super();
        clientList = new ArrayList<>();
        loadUsernames = new ArrayList<>();
        this.lobbies = new ArrayList<>();
        gameControllers = new ArrayList<>();
    }

    /**
     * create server and thread assignment to server
     */
    public static void launch() {
        Server server = new Server();
        Thread serverThread = new Thread(server);
        serverThread.start();
    }

    /**
     * open server on port 8001
     * create lobby
     * and waits for connections from clients
     */
    @Override
    public void run() {
        System.out.println("Server started");
        this.lobbies.add(new Lobby());
        ConnectionUtil conn = new ConnectionUtil();
        try {
            ServerSocket serverSocket = new ServerSocket(conn.port);
            gameControllers.add(new GameController(lobbies.get(0)));
            System.out.println("Listening on port " + conn.port + "...");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler client = new ClientHandler(this, clientSocket);
                Server.clientList.add(client);
                new Thread(client).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * send message and object to all client
     */
    public void broadcast(String message, Object... objects) {
        clientList.forEach(client -> client.sendObjects(message, objects));
    }

    public void broadcastLobby(String message, String code, Object... objects) {
        clientList.stream()
                .filter(client -> Objects.equals(client.getCode(), code))
                .forEach(client -> client.sendObjects(message, objects));
    }


    public ArrayList<ClientHandler> getClientList() {
        return clientList;
    }

    public ArrayList<Lobby> getLobbies() {
        return lobbies;
    }

    public Lobby getLobby(String code) {
        return this.lobbies.stream()
                .filter(lobby -> lobby.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public Lobby getServerLobby() {
        return this.lobbies.get(0);
    }


    public ArrayList<String> getLoadUsernames() {
        return loadUsernames;
    }

    public void addLoadUsernames(String loadUsernamesParam) {
        Server.loadUsernames.add(loadUsernamesParam);
    }

    public GameController getGameController(String code) {
        return gameControllers.stream()
                .filter(gameController -> gameController.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }


    public void addGameController(GameController gameControllerParam) {
        gameControllers.add(gameControllerParam);
    }

    public void removeLoadUsername(String username) {
        Server.loadUsernames.remove(username);
    }

    public void removeAllUsernames() {
        loadUsernames = new ArrayList<>();
    }

    public void addController(Lobby lobbyParam) throws IOException {
        lobbies.add(lobbyParam);
        gameControllers.add(new GameController(lobbyParam));
    }

    public void addController(GameController gameController) throws IOException {
        gameControllers.add(gameController);
        lobbies.add(gameController.getGame().getLobby());
    }

    public void deleteController(String code) {
        // Rimuove il controller dalla lista dei controller
        gameControllers.removeIf(gameController ->
                gameController.getCode().equals(code));

        // Rimuove la lobby dalla lista delle lobby
        lobbies.removeIf(lobby ->
                lobby.getCode().equals(code));
    }

    public void removeClient(ClientHandler clientHandler) {
        clientList.remove(clientHandler);
    }
}