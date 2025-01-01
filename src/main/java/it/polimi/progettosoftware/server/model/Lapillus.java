package it.polimi.progettosoftware.server.model;

import java.io.Serializable;

public class Lapillus implements Serializable {
    private String color;
    private int id;

    public Lapillus() {
        this.id = -1;
    }

    public Lapillus(int id, String color) {
        this();
        this.id = id;
        this.color = color;
    }

   
    public String getColor() {
        return color;
    }


    public int getId() {
        return this.id;
    }
}
