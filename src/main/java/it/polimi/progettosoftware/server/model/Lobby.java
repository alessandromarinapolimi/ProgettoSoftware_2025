package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.Serializable;
import java.util.ArrayList;

public class Lobby implements Serializable {

    private final ArrayList<User> players;
    private final ArrayList<String> chat;
    private String code;
    private ArrayList<User> ranking;
    private int isPreGameEnded;
    private boolean isWaiting;
    private boolean isInGame;
    private int rematch;
    private String mode;
    private int playersWaiting;
    private String screen;

    public Lobby() {
        this(new ArrayList<>(), "");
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
        this.mode = "new";
        this.screen = "start";
        this.playersWaiting = 0;
        this.chat = new ArrayList<>();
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

    public void removePlayer(int id) {
        if (!players.isEmpty()) {
            for (int i = 0; i < players.size(); i++) {
                if (players.get(i).getId() == id)
                    players.remove(i);
            }
        } else System.err.println("Invalid lobby size");
    }

    public ArrayList<User> getPlayers() {
        return this.players;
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

    public int getPlayersNumber() {
        return players.size();
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public String getMode() {
        return this.mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public void resetPlayersWaiting() {
        this.playersWaiting = 0;
    }

    public void setPlayerWaiting(int playersWaiting) {
        this.playersWaiting = playersWaiting;
    }

    public void playerJoinWaiting() {
        this.playersWaiting++;
    }

    public void playerLeaveWaiting() {
        this.playersWaiting--;
    }

    public boolean playersWaiting() {
        return this.playersWaiting == 2;
    }

    public boolean playerWaiting() {
        return this.playersWaiting == 1;
    }

    public String getScreen() {
        return this.screen;
    }

    public void setScreen(String screen) {
        this.screen = screen;
    }

    public int newId() {
        return Math.max(this.players.get(0).getId(), (this.players.size() > 1 ? this.players.get(1).getId() : 0)) + 1;
    }

    public ArrayList<String> getChat() {
        return this.chat;
    }

    public void newMessage(String newMessage) {
        this.chat.add(newMessage);
    }

    public void resetChat() {
        this.chat.clear();
    }
}