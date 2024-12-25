package it.polimi.progettosoftware.client.view.GUI;

import javafx.scene.image.Image;

public class GUIResourceManager {
    private static GUIResourceManager instance;
    private final Image boardImage;

    private GUIResourceManager() {
        boardImage = new Image("/images/board.png");
    }

    public static GUIResourceManager getInstance() {
        return instance == null ? (instance = new GUIResourceManager()) : instance;
    }

    public Image getBoardImage() {
        return boardImage;
    }
}