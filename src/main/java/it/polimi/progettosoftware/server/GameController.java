package it.polimi.progettosoftware.server;


import com.google.gson.*;
import it.polimi.progettosoftware.server.model.*;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Optional;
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

    public GameController(String fileName) throws IOException {
        deserializeJSON(fileName);
        turnOnLoadManager();
    }

    /**
     * Starts a new game.
     */
    public void newGame() throws IOException {
        this.isEnded = false;
        this.currentPlayer = 0;
        this.giveLapilliToPlayers();
        Lobby lobby = this.game.getLobby();
        lobby.resetRanking();
        lobby.resetRematch();
        this.startTurn();
        this.game = new Game(lobby);
    }

    /**
     * Gives lapilli to all players.
     */
    private void giveLapilliToPlayers() {
        for (User player : this.game.getPlayers())
            player.giveLapilli();
    }


    /**
     * Deserializes the game state from a JSON file.
     *
     * @param fileName Path to the JSON file.
     */
    private void deserializeJSON(String fileName) throws FileNotFoundException {
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        String filePath = "saves/" + fileName;
        File file = new File(filePath);

        if (!file.exists()) {
            throw new FileNotFoundException("The file " + fileName + " was not found.");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            JsonObject jsonData = gson.fromJson(reader, JsonObject.class);

            if (jsonData == null) {
                throw new JsonParseException("JSON file is corrupted");
            }

            // Deserializza il gioco con gestione null-safety
            JsonElement gameElement = jsonData.get("game");
            if (gameElement != null && !gameElement.isJsonNull()) {
                this.game = gson.fromJson(gameElement, Game.class);
            } else {
                throw new JsonParseException("'game' missing in JSON");
            }

            // Deserializza currentPlayer con valore di default
            this.currentPlayer = Optional.ofNullable(
                            gson.fromJson(jsonData.get("currentPlayer"), Integer.class))
                    .orElse(0);

            // Deserializza isEnded con valore di default
            this.isEnded = Optional.ofNullable(
                            gson.fromJson(jsonData.get("isEnded"), Boolean.class))
                    .orElse(false);

        } catch (IOException e) {
            throw new RuntimeException("Error during file read: " + e.getMessage(), e);
        } catch (JsonParseException e) {
            throw new RuntimeException("Error during JSON parsing: " + e.getMessage(), e);
        }
    }


    /**
     * Manages turns during game loading.
     */
    private void turnOnLoadManager() {
        User player = getCurrentPlayer();
        if (player.getTurnToken()) startTurn();
    }

    /**
     * Starts a player's turn.
     */
    private void startTurn() {
        try {
            getCurrentPlayer().setTurnToken(true);
            autosaveGame();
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
        Lapillus lapillus = new Lapillus(player.getUsername(), player.isMaster() ? "black" : "white");

        board.placeLapillus(lapillus, position);
        player.placeLapillus(position);
        board.updateNewAvailablePositions(position);

        if (player.getLapilli() == 3 && board.hasPlayerWon(player)) {
            this.isEnded = true;
            player.setScore(21);
            lobby.isInGame(false);
            return false;
        }

        if (player.getLapilli() == 3)
            lobby.preGameEnded();

        turnManager(player);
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
            lobby.isInGame(false);
            return false;
        }

        turnManager(player);
        return false;
    }


    /**
     * Saves the current game state to a file.
     */
    public void saveGame() {
        serializeJSON("saves/" + "gamesave_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".json");
    }

    /**
     * Saves the current game state to an autosave file.
     */
    public void autosaveGame() {
        serializeJSON("saves/" + "autosave.json");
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
    private void turnManager(@NotNull User currentPlayer) {
        currentPlayer.setTurnToken(false);
        this.currentPlayer = 1 - this.currentPlayer;
        startTurn();
    }

    /**
     * Ends the game and calculates scores.
     */
    // End Game
    public void endGame() {
        Lobby lobby = this.game.getLobby();
        this.reorderPlayersByScore(lobby);
        lobby.resetScore();
        lobby.resetPreGameEnded();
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

    public void setCode(String code) {

    }

    public void load() {
    }
}