package it.polimi.progettosoftware.client.view.GUI.screens;

import it.polimi.progettosoftware.client.view.GUI.GUIController;
import it.polimi.progettosoftware.server.model.User;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.net.URL;

public class StartScreenController extends BaseScreenController {
    @FXML
    private Button joinRandomGameButton;
    @FXML
    private Button newGameButton;
    @FXML
    private Button joinGameButton;
    @FXML
    private Button loadGameButton;
    @FXML
    private Button joinLoadGameButton;
    @FXML
    private Label usernameWarningLabel;
    @FXML
    private TextField usernameField;

    public static @NotNull Dialog<String> createLobbyCodeDialog(String title, String headerText) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // Create the custom dialog pane
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-overlay");

        // Safely load CSS
        URL cssUrl = StartScreenController.class.getResource("/css/StartScreen.css");
        if (cssUrl != null) {
            dialogPane.getStylesheets().add(cssUrl.toExternalForm());
        }

        // Add OK and Cancel buttons
        ButtonType joinButtonType = new ButtonType("Join", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().addAll(joinButtonType, cancelButtonType);

        // Create and configure the input field
        TextField codeField = new TextField();
        codeField.setPromptText("Enter 5-letter lobby code");
        codeField.getStyleClass().add("username-field");

        // Create an error label (initially hidden)
        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("warning-label");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Create a VBox to hold the input field and error label
        VBox content = new VBox(10);
        content.getChildren().addAll(codeField, errorLabel);
        dialogPane.setContent(content);

        // Style the dialog buttons
        Node joinButton = dialogPane.lookupButton(joinButtonType);
        if (joinButton != null) {
            joinButton.getStyleClass().add("menu-button");
            joinButton.setDisable(true); // Initially disable
        }

        Node cancelButton = dialogPane.lookupButton(cancelButtonType);
        if (cancelButton != null) {
            cancelButton.getStyleClass().add("menu-button");
        }

        // Add validation listener to the input field with guard against recursive calls
        codeField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;

            String processedText = newValue;
            boolean textChanged = false;

            // Remove non-letters
            String lettersOnly = processedText.replaceAll("[^a-zA-Z]", "");
            if (!lettersOnly.equals(processedText)) {
                processedText = lettersOnly;
                textChanged = true;
            }

            // Truncate to 5 characters if necessary
            if (processedText.length() > 5) {
                processedText = processedText.substring(0, 5);
                textChanged = true;
            }

            // Only update the text field if we made changes
            if (textChanged) {
                String finalProcessedText = processedText;
                Platform.runLater(() -> codeField.setText(finalProcessedText));
                return;
            }

            // Update UI state
            boolean isValid = processedText.length() == 5;
            if (joinButton != null) {
                joinButton.setDisable(!isValid);
            }

            errorLabel.setVisible(!isValid && !processedText.isEmpty());
            errorLabel.setManaged(!isValid && !processedText.isEmpty());
            errorLabel.setText("Please enter exactly 5 letters");
        });

        // Convert the result to uppercase when dialog is closed
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == joinButtonType) {
                String text = codeField.getText();
                return text != null ? text.toUpperCase() : null;
            }
            return null;
        });

        return dialog;
    }

    @Override
    protected void initializeScreen() {
        setupUsernameValidation();
    }

    private void updateUIBasedOnValidation(UsernameValidator.@NotNull ValidationResult result) {
        boolean isValid = result.isValid();
        joinRandomGameButton.setDisable(!isValid);
        newGameButton.setDisable(!isValid);
        joinGameButton.setDisable(!isValid);
        usernameWarningLabel.setVisible(!isValid);
        if (!isValid) {
            usernameWarningLabel.setText(result.getErrorMessage());
        }
    }

    private void setupUsernameValidation() {
        usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
            UsernameValidator.ValidationResult result = UsernameValidator.validate(newValue);
            updateUIBasedOnValidation(result);

            if (!result.isValid() && newValue.length() > UsernameValidator.MAX_LENGTH) {
                usernameField.setText(oldValue);
            }
        });

        usernameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && !newGameButton.isDisabled()) {
                onNewGame();
            }
        });
    }

    @FXML
    private void onNewGame() {
        User player = new User(usernameField.getText(), 0);
        player.setMaster(true);
        client.setPlayer(player);
        client.sendMessages("CREATELOBBY", player);
    }

    @FXML
    private void onJoinNewGame() {
        Dialog<String> dialog = createLobbyCodeDialog("Join Game", "Join an existing game lobby");

        // Show dialog and handle result
        dialog.showAndWait().ifPresent(result -> {
            client.sendMessages("JOINNEWLOBBY", usernameField.getText(), result);
        });
    }

    @FXML
    private void onLoadGame(@NotNull ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Game File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("JSON Files", "*.json"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File initialDirectory = new File(System.getProperty("user.dir"), "saves");
        fileChooser.setInitialDirectory(initialDirectory);

        GUIController.stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(GUIController.stage);

        if (selectedFile == null) return;

        client.sendMessages("LOADLOBBY", selectedFile.getName());
    }

    @FXML
    private void onJoinLoadGame() {
        Dialog<String> dialog = createLobbyCodeDialog("Join Game", "Join an existing game lobby");

        // Show dialog and handle result
        dialog.showAndWait().ifPresent(result -> {
            client.sendMessages("JOINLOADLOBBY", result);
        });
    }

    @FXML
    private void onQuickPlay() {
        User player = new User(usernameField.getText(), -1);
        client.setPlayer(player);
        client.sendMessages("QUICKPLAY", player);
    }

    public static class UsernameValidator {
        private static final int MAX_LENGTH = 12;
        private static final int MIN_LENGTH = 3;
        private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_-]{" + MIN_LENGTH + "," + MAX_LENGTH + "}$";

        public static ValidationResult validate(String username) {
            if (username == null || username.isEmpty())
                return ValidationResult.invalid("Username cannot be empty");

            if (username.length() > MAX_LENGTH)
                return ValidationResult.invalid("Username must be at most " + MAX_LENGTH + " characters");

            if (username.length() < MIN_LENGTH)
                return ValidationResult.invalid("Username must be at least " + MIN_LENGTH + " characters");

            if (!username.matches(USERNAME_PATTERN))
                return ValidationResult.invalid("Username can only contain letters, numbers, underscores, and hyphens");

            return ValidationResult.valid();
        }

        public static class ValidationResult {
            private final boolean isValid;
            private final String errorMessage;

            private ValidationResult(boolean isValid, String errorMessage) {
                this.isValid = isValid;
                this.errorMessage = errorMessage;
            }

            @Contract(value = " -> new", pure = true)
            public static @NotNull ValidationResult valid() {
                return new ValidationResult(true, null);
            }

            @Contract(value = "_ -> new", pure = true)
            public static @NotNull ValidationResult invalid(String message) {
                return new ValidationResult(false, message);
            }

            public boolean isValid() {
                return isValid;
            }

            public String getErrorMessage() {
                return errorMessage;
            }
        }
    }
}
