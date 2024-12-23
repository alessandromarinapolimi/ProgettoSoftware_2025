package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("SpellCheckingInspection")
public class Lapillus implements Serializable {
    private int position;
    private String url;
    private int id;
    private String name;
    private List<Integer> availablePositions;

    public Lapillus() {
    }

    public Lapillus(int id, String name, int position) {
        this();
        this.id = id;
        this.name = name;
        this.position = position;
        this.availablePositions = new ArrayList<Integer>();
    }

    /**
     * Converts a JSON string to a Game object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized Game object.
     */
    public static Lapillus deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Lapillus.class);
    }

    public int getPosition() {
        return this.position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Integer> getAvailablePositions() {
        return availablePositions;
    }

    public void setAvailablePositions(List<Integer> availablePositions) {
        this.availablePositions = availablePositions;
    }
}
