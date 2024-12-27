package it.polimi.progettosoftware.server.model;

import com.google.gson.Gson;

import java.io.Serializable;

public class Lapillus implements Serializable {
    private String color;
    private String name;

    public Lapillus() {
    }

    public Lapillus(String name, String color) {
        this();
        this.name = name;
        this.color = color;
    }

    /**
     * Converts a JSON string to an object.
     *
     * @param json The JSON string to deserialize.
     * @return The deserialized object.
     */
    public static Lapillus deserialize(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Lapillus.class);
    }

    public String getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

}
