package it.polimi.progettosoftware.server.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;

@SuppressWarnings("SpellCheckingInspection")
public class Lobby implements Serializable {

    private ArrayList<User> players;
    private ArrayList<User> ranking;
    private int master;
    private int isPreGameEnded;
    private boolean isWaiting;
    private boolean isInGame;
    private String code;

    public Lobby() {
        this(new ArrayList<>());
    }

    public Lobby(String code) {
        this(new ArrayList<>());
        this.code = code;
    }

    public Lobby(ArrayList<User> players) {
        this.players = players;
        this.ranking = new ArrayList<>();
        this.isPreGameEnded = 0;
        this.isWaiting = false;
        this.isInGame = false;
        this.code = "TEST"; // TODO
    }

    public Lobby(ArrayList<User> players, int master) {
        this(players);
        this.master = master;
    }

    public void addPlayerToLobby(User player) {
        if (players.size() < 3) {
            if (players.isEmpty())
                this.master = 0;
            players.add(player);
        }
    }

    public void removePlayerFromLobby(User player) {
        if (player == null)
            return;
        if (!players.isEmpty())
            players.remove(player);
        else System.err.println("Invalid lobby size");
    }

    public void removeAllPlayers() {
        this.players = new ArrayList<>();
    }


    public User getMaster() {
        return this.players.get(this.master);
    }

    public void setMaster(int master) {
        this.master = master;
    }

    public ArrayList<User> getPlayers() {
        return this.players;
    }

    public void setPlayers(ArrayList<User> players) {
        this.players = players;
    }

    public void setPlayer(User player, int index) {
        this.players.set(index, player);
    }

    public ArrayList<String> getPlayersUsernames() {
        return players.stream()
                .map(User::getUsername)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public boolean isPreGameEnded() {
        if (isInGame)
            return this.isPreGameEnded == this.players.size();
        else
            return false;
    }

    public void preGameEnded() {
        this.isPreGameEnded++;
    }

    public void resetPreGameEnded() {
        this.isPreGameEnded = 0;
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

    public void setWaiting(boolean waiting) {
        this.isWaiting = waiting;
    }

    public boolean isInGame() {
        return this.isInGame;
    }

    public void setIsInGame(boolean isInGame) {
        this.isInGame = isInGame;
    }

    public ArrayList<User> getRanking() {
        return this.ranking;
    }

    public void setRanking(ArrayList<User> ranking) {
        this.ranking = ranking;
    }

    public int getNumOfPlayers() {
        return players.size();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }


}
