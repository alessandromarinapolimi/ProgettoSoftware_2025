package it.polimi.progettosoftware.client.view.GUI.objects;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class DialogCode {

    public static @NotNull Dialog<String> createLobbyCodeDialog(String title, String headerText) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.getStylesheets().add(
                Objects.requireNonNull(
                        DialogCode.class.getResource("/css/StartScreen.css")
                ).toExternalForm()
        );

        TextField codeField = new TextField();
        codeField.setPromptText("Enter 5-letter lobby code");
        codeField.getStyleClass().add("username-field");

        Label errorLabel = new Label("Please enter exactly 5 letters");
        errorLabel.getStyleClass().add("warning-label");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        VBox content = new VBox(10);
        content.getChildren().addAll(codeField, errorLabel);
        dialogPane.setContent(content);

        ButtonType joinButton = new ButtonType("Join", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().addAll(joinButton, cancelButton);

        // Validation
        codeField.textProperty().addListener((obs, old, newValue) -> {
            String filtered = newValue.replaceAll("[^a-zA-Z]", "").toUpperCase();
            if (!newValue.equals(filtered)) {
                codeField.setText(filtered);
            }
            if (filtered.length() > 5) {
                codeField.setText(old);
            }

            boolean isValid = filtered.length() == 5;
            dialogPane.lookupButton(joinButton).setDisable(!isValid);
            errorLabel.setVisible(!isValid && !filtered.isEmpty());
            errorLabel.setManaged(!isValid && !filtered.isEmpty());
        });

        dialog.setResultConverter(dialogButton ->
                dialogButton == joinButton ? codeField.getText().toUpperCase() : null
        );

        return dialog;
    }
}