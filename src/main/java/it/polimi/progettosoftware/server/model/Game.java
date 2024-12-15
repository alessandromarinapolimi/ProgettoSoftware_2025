package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;

public class Game implements Serializable {
    private Board board;
    private Lobby lobby;

    public Game(Lobby lobby) throws IOException {
        this.lobby = lobby;
        this.board = new Board();
    }

    /**
     * Converts a JSON string to a Game object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized Game object.
     */
    public static Game deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Game.class);
    }

    public ArrayList<Lapillus> getPlayerLapilli(User player) {
        return this.lobby.getPlayers().stream().filter(p -> p.equals(player)).findFirst().map(User::getLapilli).orElseThrow(() -> new RuntimeException("Lapilli not found for the specified player"));
    }

    public Board getBoard() {
        return this.board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public Lobby getLobby() {
        return this.lobby;
    }

    public void setLobby(Lobby lobby) {
        this.lobby = lobby;
    }

    public ArrayList<User> getPlayers() {
        return this.lobby.getPlayers();
    }


}
