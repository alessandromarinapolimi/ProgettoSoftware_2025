package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.IntStream;


/**
 * Represents the game board containing the player's lapilli.
 */
@SuppressWarnings("SpellCheckingInspection")
public class Board implements Serializable {

    private final boolean[] availablePositions;
    private ArrayList<Lapillus> lapilli;

    public Board() throws IOException {
        this.availablePositions = new boolean[]{true, true, true, true, true, true, true, true, true};
        this.lapilli = new ArrayList<>(Collections.nCopies(9, new Lapillus()));
    }

    /**
     * Converts a JSON string to a board object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized board object.
     */
    public static Board deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Board.class);
    }


    public boolean[] getAvailablePositions() {
        return this.availablePositions.clone();
    }


    public void updateNewAvailablePositions(int newPosition) {
        this.availablePositions[newPosition] = false;
    }

    public void updateOldAvailablePositions(int oldPosition) {
        this.availablePositions[oldPosition] = true;
    }

    public void placeLapillus(@NotNull Lapillus lapillus, int newPosition) {
        this.lapilli.set(newPosition, lapillus);
    }

    public void moveLapillus(int newPosition, int oldPosition) {
        Lapillus lapillus = this.lapilli.get(oldPosition);
        this.lapilli.set(oldPosition, new Lapillus());
        this.lapilli.set(newPosition, lapillus);
    }

    public boolean hasPlayerWon(@NotNull User player) {
        String username = player.getUsername();
        int score = player.getScore();

        return score == 21 ||
                (score == 12 && Objects.equals(this.lapilli.get(8).getName(), username)) ||
                (this.isTrioAtIndex(username, 0, 6, 7)) ||
                this.isTrio(username);
    }

    private boolean isTrioAtIndex(String username, int firstIndex, int secondIndex, int thirdIndex) {
        return Objects.equals(this.lapilli.get(firstIndex).getName(), username) &&
                Objects.equals(this.lapilli.get(secondIndex).getName(), username) &&
                Objects.equals(this.lapilli.get(thirdIndex).getName(), username);
    }

    //    private boolean isTrio(String username) {
    //        for (int i = 0; i < 6; i++) {
    //            if (this.isTrioAtIndex(username, i, i+1, i+2)) {
    //                return true;
    //            }
    //        }
    //        return false;
    //    }
    private boolean isTrio(String username) {
        return IntStream.range(0, 6)
                .anyMatch(i -> isTrioAtIndex(username, i, i + 1, i + 2));
    }


    public ArrayList<Lapillus> getLapilli() {
        return lapilli;
    }

    public void setLapilli(ArrayList<Lapillus> lapilli) {
        this.lapilli = lapilli;
    }

    public boolean validPosition(int newPosition, int oldPosition) {
        // Caso speciale per la posizione centrale
        if (oldPosition == 8) return availablePositions[newPosition];

        // Controlla se la nuova posizione è al centro
        if (newPosition == 8) return availablePositions[8];

        // Controlla se la nuova posizione è quella opposta (attraverso il centro)
        if (availablePositions[8]) {
            int oppositeIndex = oldPosition < 4 ? oldPosition + 4 : oldPosition - 4;
            if (newPosition == oppositeIndex) return availablePositions[oppositeIndex];
        }

        // Controlla le posizioni adiacenti in senso orario
        int counter = (oldPosition + 1) % 8;
        while (counter != oldPosition) {
            if (!availablePositions[counter]) break;
            if (counter == newPosition) return true;
            counter = (counter + 1) % 8;
        }

        // Controlla le posizioni adiacenti in senso antiorario
        counter = (oldPosition + 7) % 8;
        while (counter != oldPosition) {
            if (!availablePositions[counter]) break;
            if (counter == newPosition) return true;
            counter = (counter + 7) % 8;
        }

        return false;
    }

}