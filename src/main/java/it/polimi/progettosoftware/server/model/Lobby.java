package it.polimi.progettosoftware.server.model;


import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Represents a lobby in the system, managing players, chat, and game state.
 */
public class Lobby implements Serializable {

    private final ArrayList<Message> chat;
    private ArrayList<User> players;
    private String code;
    private ArrayList<User> ranking;
    private int isPreGameEnded;
    private boolean isWaiting;
    private int rematch;
    private String mode;
    private int playersWaiting;
    private String screen;

    /**
     * Default constructor that initializes a lobby with default settings and no code.
     */
    public Lobby() {
        this(new ArrayList<>(), "");
    }

    /**
     * Constructor that initializes a lobby with a specific code.
     *
     * @param code the unique code identifying the lobby.
     */
    public Lobby(String code) {
        this(new ArrayList<>(), code);
    }

    /**
     * Constructor that initializes a lobby with a list of players and a code.
     *
     * @param players the list of players in the lobby.
     * @param code    the unique code identifying the lobby.
     */
    public Lobby(ArrayList<User> players, String code) {
        this.players = players;
        this.ranking = new ArrayList<>();
        this.isPreGameEnded = 0;
        this.isWaiting = false;
        this.code = code;
        this.mode = "new";
        this.screen = "start";
        this.playersWaiting = 0;
        this.chat = new ArrayList<>();
    }

    public <T extends Serializable> T deepCopy() {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(this);
            oos.flush();
            oos.close();

            ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
            ObjectInputStream ois = new ObjectInputStream(bis);
            @SuppressWarnings("unchecked")
            T copy = (T) ois.readObject();
            ois.close();
            return copy;
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error during deep copy", e);
        }
    }

    /**
     * Adds a player to the lobby if the maximum number of players is not exceeded.
     *
     * @param player the player to add.
     */
    public void addPlayer(User player) {
        if (players.size() < 2) {
            players.add(player);
        }
    }

    /**
     * Removes a player from the lobby based on their ID.
     */
    public void removePlayer(int index) {
        if (players.isEmpty()) {
            throw new IllegalStateException("Lobby is empty");
        }

        this.players.remove(index);
    }

    public int removePlayerScore(int id) {
        if (players.isEmpty()) {
            throw new IllegalStateException("Lobby is empty");
        }

        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getId() == id) {
                players.get(i).setScore(-1);
                return i;
            }
        }
        return -1;
    }

    /**
     * Gets the list of players in the lobby.
     *
     * @return the list of players.
     */
    public ArrayList<User> getPlayers() {
        return this.players;
    }

    public void setPlayers(User player) {
        this.players = new ArrayList<>();
        this.players.add(player);
    }

    /**
     * Checks if the pre-game phase has ended for all players.
     *
     * @return true if pre-game has ended for all players, false otherwise.
     */
    public boolean isPreGameEnded() {
        return this.isPreGameEnded == this.players.size();
    }

    /**
     * Marks the pre-game phase as ended for one player.
     */
    public void preGameEnded() {
        this.isPreGameEnded++;
    }

    /**
     * Resets the pre-game ended status for all players.
     */
    public void resetPreGameEnded() {
        this.isPreGameEnded = 0;
    }

    /**
     * Resets the score for all players in the lobby.
     */
    public void resetScore() {
        for (User player : players) player.setScore(0);
    }

    /**
     * Checks if the lobby is in a waiting state.
     *
     * @return true if the lobby is waiting, false otherwise.
     */
    public boolean isWaiting() {
        return this.isWaiting;
    }

    /**
     * Sets the waiting state of the lobby.
     *
     * @param waiting the new waiting state.
     */
    public void isWaiting(boolean waiting) {
        this.isWaiting = waiting;
    }

    /**
     * Gets the ranking of players in the lobby.
     *
     * @return the ranking of players.
     */
    public ArrayList<User> getRanking() {
        return this.ranking;
    }

    /**
     * Gets the number of players in the lobby.
     *
     * @return the number of players.
     */
    public int getPlayersNumber() {
        return players.size();
    }

    /**
     * Gets the unique code of the lobby.
     *
     * @return the lobby code.
     */
    public String getCode() {
        return this.code;
    }

    /**
     * Sets the unique code of the lobby.
     *
     * @param code the new lobby code.
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Resets the ranking of players in the lobby.
     */
    public void resetRanking() {
        this.ranking = new ArrayList<>();
    }

    /**
     * Increments the rematch counter for the lobby.
     */
    public void rematch() {
        this.rematch++;
    }

    /**
     * Checks if all players have agreed to a rematch.
     *
     * @return true if all players agreed, false otherwise.
     */
    public boolean getRematch() {
        return this.rematch == 2;
    }

    /**
     * Resets the rematch counter.
     */
    public void resetRematch() {
        this.rematch = 0;
    }

    /**
     * Gets the current mode of the lobby.
     *
     * @return the lobby mode.
     */
    public String getMode() {
        return this.mode;
    }

    /**
     * Sets the mode of the lobby.
     *
     * @param mode the new lobby mode.
     */
    public void setMode(String mode) {
        this.mode = mode;
    }

    /**
     * Resets the count of players waiting to join.
     */
    public void resetPlayersWaiting() {
        this.playersWaiting = 0;
    }

    /**
     * Sets the number of players waiting to join to one.
     */
    public void firstPlayerWaiting() {
        this.playersWaiting = 1;
    }

    /**
     * Increments the count of players waiting to join.
     */
    public void playerJoinWaiting() {
        this.playersWaiting++;
    }

    /**
     * Decrements the count of players waiting to join.
     */
    public void playerLeaveWaiting() {
        this.playersWaiting--;
    }

    /**
     * Checks if there are exactly two players waiting.
     *
     * @return true if two players are waiting, false otherwise.
     */
    public boolean playersWaiting() {
        return this.playersWaiting == 2;
    }

    /**
     * Gets the current screen displayed in the lobby.
     *
     * @return the screen name.
     */
    public String getScreen() {
        return this.screen;
    }

    /**
     * Sets the current screen displayed in the lobby.
     *
     * @param screen the new screen name.
     */
    public void setScreen(String screen) {
        this.screen = screen;
    }

    /**
     * Generates a new unique ID for a player based on the current players' IDs.
     *
     * @return the new unique ID.
     */
    public int newId() {
        return Math.max(this.players.get(0).getId(), (this.players.size() > 1 ? this.players.get(1).getId() : 0)) + 1;
    }

    /**
     * Gets the chat messages in the lobby.
     *
     * @return the list of chat messages.
     */
    public ArrayList<Message> getChat() {
        return this.chat;
    }

    /**
     * Adds a new message to the lobby chat.
     *
     * @param newMessage the new chat message.
     */
    public void newMessage(Message newMessage) {
        this.chat.add(newMessage);
    }

    /**
     * Clears all chat messages in the lobby.
     */
    public void resetChat() {
        this.chat.clear();
    }

    /**
     * Reorders players based on their scores.
     */
    public void reorderPlayersByScore() {
        this.ranking = this.players.stream()
                .sorted(Comparator.comparingInt(User::getScore).reversed())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public void resetTurns() {
        players.getFirst().setTurnToken(true);
        players.getLast().setTurnToken(false);
    }

    public void playerSurrender(@NotNull User user) {
        if (players.get(0).getId() == user.getId()) {
            players.get(0).setScore(0);
            players.get(1).setScore(21);
        } else {
            players.get(0).setScore(21);
            players.get(1).setScore(0);
        }
    }
}
