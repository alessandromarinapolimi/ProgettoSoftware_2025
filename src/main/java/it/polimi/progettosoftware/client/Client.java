package it.polimi.progettosoftware.client;


import it.polimi.progettosoftware.server.ConnectionUtil;
import it.polimi.progettosoftware.server.model.Board;
import it.polimi.progettosoftware.server.model.Lobby;
import it.polimi.progettosoftware.server.model.User;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Array;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Client {
    protected static ObjectOutputStream out;
    protected static ObjectInputStream in;
    protected static User player;
    protected static Board board;
    protected static ConnectionUtil conn;
    protected Lobby lobby;
    protected Socket socket;
    protected boolean ping;
    protected boolean disconnection;
    String persistentMode;

    protected Client() {
    }

    @NotNull
    public static List<Object> getObjects(@NotNull ObjectInputStream in) throws IOException, ClassNotFoundException {
        List<Object> receivedObjects = new ArrayList<>();
        Object obj;
        while ((obj = in.readUnshared()) != null)
            if (obj.getClass().isArray())
                for (int i = 0; i < Array.getLength(obj); i++)
                    receivedObjects.add(Array.get(obj, i));
            else
                receivedObjects.add(obj);
        return receivedObjects;
    }


    public @NotNull List<Object> readObjects(@NotNull ObjectInputStream in) throws IOException, ClassNotFoundException {
        return getObjects(in);
    }


    public void sendMessages(Object @NotNull ... messages) {
        try {
            for (Object obj : messages) {
                out.writeUnshared(obj);
                out.flush();
            }
            out.writeObject(null);
            out.reset();
            out.flush();
        } catch (IOException e) {
            System.out.println("Connection with server failed");
        }
    }

    /**
     * set disconnection=true
     * close the connection with the server
     */
    public void close() {
        disconnection = true;
        try {
            socket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * update player with the relative player into lobby sent by client handler
     */
    public void updatePlayerFromLobby(Lobby lobbyParam) {
        lobby = lobbyParam;
        for (User user : lobby.getPlayers())
            if (Objects.equals(user.getUsername(), player.getUsername()))
                player = user;

    }


    public Lobby getLobby() {
        return lobby;
    }

    public void setLobby(Lobby lobbyParam) {
        lobby = lobbyParam;
    }

    public Board getBoard() {
        return board;
    }

    public User getPlayer() {
        return player;
    }

    public void setPlayer(User playerParam) {
        player = playerParam;
    }

    public String getPersistentMode() {
        return this.persistentMode;
    }

    /**
     * set ping=false and pong server to verify that is still connected
     */
    public abstract void pong();

    public abstract void handleResponse(@NotNull List<Object> streamObjects) throws IOException, ClassNotFoundException, InterruptedException;

    public abstract void updateLobby(Lobby lobbyParam);

    public abstract void updateBoard(Board boardParam, Integer newPosition, Integer oldPosition);

    public abstract void updatePlayer(User playerParam) throws IOException, InterruptedException;

    public abstract void updateLobbyChangeScene(Lobby lobby, Boolean isEnded) throws IOException, InterruptedException;

    public abstract void endGame();

    public abstract void goToResultScreen();
}