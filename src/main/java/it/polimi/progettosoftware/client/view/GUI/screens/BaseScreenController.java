package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.client.view.GUI.GUIResourceManager;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public abstract class BaseScreenController extends GUIController {
    @FXML
    protected StackPane root;
    @FXML
    protected ImageView backgroundImage;

    @FXML
    public void initialize() {
        backgroundImage.setImage(GUIResourceManager.getInstance().getBoardImage());
        resizeManager(root, backgroundImage);
        initializeScreen();
    }

    // Template method to be implemented by concrete controllers
    protected abstract void initializeScreen();
}