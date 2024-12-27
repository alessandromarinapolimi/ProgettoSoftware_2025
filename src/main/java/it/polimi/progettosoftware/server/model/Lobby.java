package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class Lobby implements Serializable {

    private final String code;
    private final ArrayList<User> players;
    private ArrayList<User> ranking;
    private int isPreGameEnded;
    private boolean isWaiting;
    private boolean isInGame;
    private int rematch;

    public Lobby() {
        this(new ArrayList<>(), "SERVER");
    }

    public Lobby(String code) {
        this(new ArrayList<>(), code);
    }

    public Lobby(ArrayList<User> players, String code) {
        this.players = players;
        this.ranking = new ArrayList<>();
        this.isPreGameEnded = 0;
        this.isWaiting = false;
        this.isInGame = false;
        this.code = code;
    }

    /**
     * Converts a JSON string to an object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized object.
     */
    public static Lobby deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Lobby.class);
    }

    public void addPlayer(User player) {
        if (players.size() < 2) {
            players.add(player);
        }
    }

    public void removePlayer(User player) {
        if (player == null)
            return;
        if (!players.isEmpty())
            players.remove(player);
        else System.err.println("Invalid lobby size");
    }

    public ArrayList<User> getPlayers() {
        return this.players;
    }

    public ArrayList<String> getPlayersUsernames() {
        return players.stream()
                .map(User::getUsername)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public boolean isPreGameEnded() {
        return this.isInGame && this.isPreGameEnded == this.players.size();
    }

    public void preGameEnded() {
        this.isPreGameEnded++;
    }

    public void resetPreGameEnded() {
        this.isPreGameEnded = 0;
    }

    public void resetScore() {
        for (User player : players) player.setScore(0);
    }

    public ArrayList<ArrayList<Lapillus>> getAllLapilli() {
        ArrayList<ArrayList<Lapillus>> lapilli = new ArrayList<>();
        for (User player : this.players) {
            lapilli.add(player.getLapilli());
        }
        return lapilli;
    }

    public boolean isWaiting() {
        return this.isWaiting;
    }

    public void isWaiting(boolean waiting) {
        this.isWaiting = waiting;
    }

    public boolean isInGame() {
        return this.isInGame;
    }

    public void isInGame(boolean isInGame) {
        this.isInGame = isInGame;
    }

    public ArrayList<User> getRanking() {
        return this.ranking;
    }

    public void setRanking(ArrayList<User> ranking) {
        this.ranking = ranking;
    }

    public int getPLayersNumber() {
        return players.size();
    }

    public String getCode() {
        return this.code;
    }

    public void resetRanking() {
        this.ranking = new ArrayList<>();
    }

    public void rematch() {
        this.rematch++;
    }

    public boolean getRematch() {
        return this.rematch == 2;
    }

    public void resetRematch() {
        this.rematch = 0;
    }
}