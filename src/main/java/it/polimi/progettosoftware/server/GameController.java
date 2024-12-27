package it.polimi.progettosoftware.server;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import it.polimi.progettosoftware.server.model.*;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * GameController class handles the game logic and state transitions.
 */
@SuppressWarnings("SpellCheckingInspection")
public class GameController {
    private Game game;
    private int currentPlayer;
    private boolean isEnded;

    /**
     * Constructs a new {@code GameController} with a given {@code Lobby}.
     * Initializes a new {@code Game}.
     *
     * @param lobby the lobby from which the game is created
     * @throws IOException if an I/O error occurs
     */
    public GameController(Lobby lobby) throws IOException {
        this.game = new Game(lobby);
    }

    /**
     * Constructs a new {@code GameController} by loading a game state from a file.
     *
     * @param fileName the name of the file containing the saved game state
     */
    public GameController(String fileName) {
        loadGame(fileName);
    }

    /**
     * Starts a new game.
     */
    public void newGame() {
        this.isEnded = false;
        this.currentPlayer = 0;
        this.giveLapilliToPlayers();
        this.game.getLobby().resetRanking();
        this.startTurn();
    }

    /**
     * Gives lapilli to all players.
     */
    private void giveLapilliToPlayers() {
        for (User player : this.game.getPlayers())
            player.giveLapilli();
    }


    /**
     * Loads a game state from a file.
     *
     * @param fileName Path to the saved game file.
     */
    public void loadGame(String fileName) {
        deserializeJSON(fileName);
        turnOnLoadManager();
    }

    /**
     * Deserializes the game state from a JSON file.
     *
     * @param fileName Path to the JSON file.
     */
    private void deserializeJSON(String fileName) {
        Gson gson = new Gson();
        String filePath = "saves/" + fileName;
        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println("Error: File " + fileName + " not found.");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            JsonObject jsonData = gson.fromJson(reader, JsonObject.class);
            this.game = gson.fromJson(jsonData.get("game"), new TypeToken<Game>() {
            }.getType()); // Deserialize game
            Integer currentPlayerValue = gson.fromJson(jsonData.get("currentPlayer"), new TypeToken<Integer>() {
            }.getType()); // Deserialize currentPlayer
            this.currentPlayer = Objects.requireNonNullElse(currentPlayerValue, 0);
            Boolean isEndedValue = gson.fromJson(jsonData.get("isEnded"), new TypeToken<Boolean>() {
            }.getType()); // Deserialize isEnded
            this.isEnded = Objects.requireNonNullElse(isEndedValue, false);
        } catch (IOException | NullPointerException e) {
            System.err.println("Error: " + e); // change
        }
    }


    /**
     * Manages turns during game loading.
     */
    private void turnOnLoadManager() {
        User player = this.game.getLobby().getPlayers().get(currentPlayer);
        if (player.getTurnToken()) startTurn();
    }

    /**
     * Starts a player's turn.
     */
    private void startTurn() {
        try {
            this.game.getLobby().getPlayers().get(currentPlayer).setTurnToken(true);
        } catch (IndexOutOfBoundsException e) {
            //todo solo un player nella lobby per qualche motivo
        }
    }


    // PLACE LAPILLUS

    /**
     * Places a lapillus on the board.
     *
     * @param position Position where to place the lapillus.
     */
    public boolean placeLapillus(int position) {
        Board board = this.game.getBoard();
        if (!board.getAvailablePositions()[position])
            return true;
        Lobby lobby = this.game.getLobby();
        User player = lobby.getPlayers().get(this.currentPlayer);
        Lapillus lapillus = new Lapillus(player.getLapilli().size(), player.getUsername(), position, player.isMaster() ? "black" : "white");

        board.placeLapillus(lapillus, position);
        player.placeLapillus(lapillus, position);
        board.updateNewAvailablePositions(position);

        if (player.getLapilli().size() == 3 && board.hasPlayerWon(player)) {
            this.isEnded = true;
            player.setScore(21);
            lobby.setIsInGame(false);
            return false;
        }

        if (player.getLapilli().size() == 3)
            lobby.preGameEnded();

        turnManager(player, lobby);
        return false;
    }

    public boolean moveLapillus(int newPosition, int oldPosition) {
        Board board = this.game.getBoard();
        if (!board.validPosition(newPosition, oldPosition))
            return true;
        Lobby lobby = this.game.getLobby();
        User player = lobby.getPlayers().get(this.currentPlayer);

        board.moveLapillus(newPosition, oldPosition);
        player.moveLapillus(newPosition, oldPosition);

        board.updateOldAvailablePositions(oldPosition);
        board.updateNewAvailablePositions(newPosition);

        if (board.hasPlayerWon(player)) {
            this.isEnded = true;
            player.setScore(21);
            lobby.setIsInGame(false);
            return false;
        }

        turnManager(player, lobby);
        return false;
    }


    /**
     * Saves the current game state to a file.
     */
    public void saveGame(boolean createNewFile) {
        String savesDirectory = "saves/";
        String filePath;
        if (createNewFile) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String currentTimeStamp = dateFormat.format(new Date());
            filePath = savesDirectory + "gamesave_" + currentTimeStamp + ".json";
        } else
            filePath = savesDirectory + "autosave.json"; // Path to existing "autosave" file
        serializeJSON(filePath);
    }

    /**
     * Serializes the game state to a JSON file.
     *
     * @param filePath Path to the JSON file.
     */
    private void serializeJSON(String filePath) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) { // Pass false to FileWriter to overwrite existing file
            JsonObject jsonData = new JsonObject();
            jsonData.add("game", gson.toJsonTree(this.game));      // Serialize game
            jsonData.addProperty("currentPlayer", this.currentPlayer); // Serialize currentPlayer
            jsonData.addProperty("isEnded", this.isEnded); // Serialize isEnded
            writer.write(gson.toJson(jsonData));  // Write JSON data to file
        } catch (IOException e) {
            System.err.println("Error: " + e);
        }
    }

    /**
     * Manages turns during the game.
     */
    private void turnManager(@NotNull User currentPlayer, Lobby lobby) {
        currentPlayer.setTurnToken(false);
        this.currentPlayer = 1 - this.currentPlayer;
        startTurn();
    }

    /**
     * Ends the game and calculates scores.
     */
    // End Game
    public void endGame() throws IOException {
        Lobby lobby = this.game.getLobby();
        this.reorderPlayersByScore(lobby);
        lobby.resetScore();
        lobby.resetPreGameEnded();
        this.game = new Game(lobby);

    }

    /**
     * Reorders players based on their scores.
     */
    private void reorderPlayersByScore(@NotNull Lobby lobby) {
        lobby.setRanking(
                lobby.getPlayers().stream()
                        .sorted(Comparator.comparingInt(User::getScore).reversed())
                        .collect(Collectors.toCollection(ArrayList::new))
        );
    }

    /**
     * Gets the current player.
     *
     * @return the current player
     */
    public User getCurrentPlayer() {
        return this.game.getLobby().getPlayers().get(currentPlayer);
    }

    /**
     * Gets the game instance.
     *
     * @return the game instance
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Gets the ordered list of players.
     *
     * @return the ordered list of players
     */
    public ArrayList<User> getOrderedPlayers() {
        return this.game.getLobby().getPlayers();
    }

    /**
     * Sets the ordered list of players.
     *
     * @param users the new list of players
     */
    public void setOrderedPlayers(ArrayList<User> users) {
        this.game.getLobby().setPlayers(users);
    }

    /**
     * Checks if the game has ended.
     *
     * @return true if the game has ended, false otherwise
     */
    public boolean isEnded() {
        return this.isEnded;
    }


    public String getCode() {
        return this.game.getLobby().getCode();
    }
}