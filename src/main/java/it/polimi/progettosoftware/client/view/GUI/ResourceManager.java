package it.polimi.progettosoftware.client.view.GUI;

import javafx.scene.image.Image;

public class ResourceManager {
    private static ResourceManager instance;
    private final Image boardImage;

    private ResourceManager() {
        boardImage = new Image("/images/board.png");
    }

    public static ResourceManager getInstance() {
        return instance == null ? (instance = new ResourceManager()) : instance;
    }

    public Image getBoardImage() {
        return boardImage;
    }
}