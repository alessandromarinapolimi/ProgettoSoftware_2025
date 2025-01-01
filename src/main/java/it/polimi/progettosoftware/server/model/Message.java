package it.polimi.progettosoftware.server.model;

import java.io.Serializable;

public class Message implements Serializable {
    String message;
    int id;

    public Message(String message, int id) {
        this.message = message;
        this.id = id;
    }

    public int getFrom() {
        return this.id;
    }

    public String getMessage() {
        return this.message;
    }
}
