package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.Serializable;

public class User implements Serializable {
    private int lapilli;
    private String username;
    private boolean turnToken;
    private boolean isMaster;
    private int score;
    private int id;

    public User() {
        this.username = "";
        score = 0;
        lapilli = 0;
        isMaster = false;
        id = -1;
    }

    public User(int id) {
        this();
        this.id = id;
    }

    public User(String username, int id) {
        this(id);
        this.username = username;
    }


    /**
     * Converts a JSON string to an object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized object.
     */
    public static User deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, User.class);
    }

    public int getLapilli() {
        return this.lapilli;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void giveLapilli() {
        this.lapilli = 0;
    }

    private int calculatePoints(int position) {
        return switch (position) {
            case 0 -> 7;
            case 1 -> 8;
            case 2 -> 3;
            case 3 -> 2;
            case 4 -> 1;
            case 5 -> 0;
            case 6 -> 5;
            case 7 -> 6;
            case 8 -> 4;
            default -> throw new IllegalArgumentException("Invalid position: " + position);
        };
    }

    public void placeLapillus(int position) {
        this.lapilli++;
        this.score += calculatePoints(position);
    }

    public void moveLapillus(int newPosition, int oldPosition) {
        int oldPoints = calculatePoints(oldPosition);
        int newPoints = calculatePoints(newPosition);

        this.score -= oldPoints;
        this.score += newPoints;
    }

    public boolean getTurnToken() {
        return turnToken;
    }

    public void setTurnToken(boolean tokenValue) {
        this.turnToken = tokenValue;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isMaster() {
        return this.isMaster;
    }

    public void setMaster(boolean isMaster) {
        this.isMaster = isMaster;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
