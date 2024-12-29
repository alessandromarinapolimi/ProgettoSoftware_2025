package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.Serializable;

/**
 * Represents a user in the system. A user has attributes like username, score, lapilli count,
 * and roles such as being the master or having a turn token.
 */
public class User implements Serializable {
    private int lapilli;
    private String username;
    private boolean turnToken;
    private boolean isMaster;
    private int score;
    private int id;

    /**
     * Default constructor that initializes a user with default values.
     */
    public User() {
        this.username = "";
        score = 0;
        lapilli = 0;
        isMaster = false;
        id = -1;
    }

    /**
     * Constructor that initializes a user with a specific ID.
     *
     * @param id the ID of the user.
     */
    public User(int id) {
        this();
        this.id = id;
    }

    /**
     * Constructor that initializes a user with a specific username and ID.
     *
     * @param username the username of the user.
     * @param id       the ID of the user.
     */
    public User(String username, int id) {
        this(id);
        this.username = username;
    }

    /**
     * Converts a JSON string to a User object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized User object.
     */
    public static User deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, User.class);
    }

    /**
     * Gets the number of lapilli the user has.
     *
     * @return the number of lapilli.
     */
    public int getLapilli() {
        return this.lapilli;
    }

    /**
     * Gets the username of the user.
     *
     * @return the username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username of the user.
     *
     * @param username the new username.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Resets the user's lapilli count to zero.
     */
    public void giveLapilli() {
        this.lapilli = 0;
    }

    /**
     * Calculates the points for a given position.
     *
     * @param position the position on the board.
     * @return the points associated with the position.
     * @throws IllegalArgumentException if the position is invalid.
     */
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

    /**
     * Places a lapillus on a specific position and updates the score accordingly.
     *
     * @param position the position where the lapillus is placed.
     */
    public void placeLapillus(int position) {
        this.lapilli++;
        this.score += calculatePoints(position);
    }

    /**
     * Moves a lapillus from one position to another and updates the score accordingly.
     *
     * @param newPosition the new position of the lapillus.
     * @param oldPosition the previous position of the lapillus.
     */
    public void moveLapillus(int newPosition, int oldPosition) {
        int oldPoints = calculatePoints(oldPosition);
        int newPoints = calculatePoints(newPosition);

        this.score -= oldPoints;
        this.score += newPoints;
    }

    /**
     * Gets the value of the turn token.
     *
     * @return true if the user has the turn token, false otherwise.
     */
    public boolean getTurnToken() {
        return turnToken;
    }

    /**
     * Sets the value of the turn token.
     *
     * @param tokenValue the new value of the turn token.
     */
    public void setTurnToken(boolean tokenValue) {
        this.turnToken = tokenValue;
    }

    /**
     * Gets the score of the user.
     *
     * @return the score.
     */
    public int getScore() {
        return score;
    }

    /**
     * Sets the score of the user.
     *
     * @param score the new score.
     */
    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Checks if the user is the master.
     *
     * @return true if the user is the master, false otherwise.
     */
    public boolean isMaster() {
        return this.isMaster;
    }

    /**
     * Sets the master status of the user.
     *
     * @param isMaster true if the user is to be set as master, false otherwise.
     */
    public void setMaster(boolean isMaster) {
        this.isMaster = isMaster;
    }

    /**
     * Gets the ID of the user.
     *
     * @return the ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the ID of the user.
     *
     * @param id the new ID.
     */
    public void setId(int id) {
        this.id = id;
    }
}
