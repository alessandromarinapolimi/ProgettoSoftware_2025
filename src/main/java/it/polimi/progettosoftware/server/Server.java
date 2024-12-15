package it.polimi.progettosoftware.server;


import it.polimi.progettosoftware.server.model.Lobby;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server implements Runnable {
    private static ArrayList<ClientHandler> clientList;
    private static GameController gameController;
    private static ArrayList<String> loadUsernames;
    private ArrayList<Lobby> lobbies;

    public Server() {
        super();
        clientList = new ArrayList<>();
        loadUsernames = new ArrayList<>();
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
        this.lobbies = new ArrayList<>();
        this.lobbies.add(new Lobby());
        ConnectionUtil conn = new ConnectionUtil();
        try {
            ServerSocket serverSocket = new ServerSocket(conn.port);
            this.setGameController(new GameController(lobbies.get(0)));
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
        for (ClientHandler client : clientList) {
            try {
                client.sendObjects(message, objects);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }


    public ArrayList<ClientHandler> getClientList() {
        return clientList;
    }

    public Lobby getLobby(int index) {
        return this.lobbies.get(index);
    }

    public Lobby getLobby() {
        return this.lobbies.get(0);
    }

    public void setLobby(Lobby lobbyParam) {
        lobbies.set(0, lobbyParam);
    }

    public void setLobby(Lobby lobbyParam, int index) {
        lobbies.set(index, lobbyParam);
    }

    public ArrayList<String> getLoadUsernames() {
        return loadUsernames;
    }

    public void addLoadUsernames(String loadUsernamesParam) {
        Server.loadUsernames.add(loadUsernamesParam);
    }

    public GameController getGameController() {
        return Server.gameController;
    }

    public void setGameController(GameController gameControllerParam) {
        gameController = gameControllerParam;
    }

    public void removeLoadUsername(String username) {
        Server.loadUsernames.remove(username);
    }

    public void removeAllUsernames() {
        loadUsernames = new ArrayList<>();
    }
}