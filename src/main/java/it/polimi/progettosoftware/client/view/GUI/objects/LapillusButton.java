package it.polimi.progettosoftware.client.view.GUI.objects;

import javafx.scene.control.Button;

public class LapillusButton extends Button {
    private final int index;

    public LapillusButton(int index) {
        super();
        this.index = index;
    }

    public int getIndex() {
        return index;
    }
}
