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
import java.util.Objects;

public class StartScreenController extends BaseScreenController {
    public Button joinLoadGameButton;
    @FXML
    private Button newGameButton;
    @FXML
    private Button loadGameButton;
    @FXML
    private Button joinGameButton;
    @FXML
    private Button exitGameButton;
    @FXML
    private Label usernameWarningLabel;
    @FXML
    private TextField usernameField;

    @Override
    protected void initializeScreen() {
        setupUsernameValidation();
        setupExitHandler();
    }

    private void setupExitHandler() {
        if (exitGameButton != null) {
            Platform.runLater(() -> {
                exitGameButton.setOnAction(this::exitGame);
                Stage primaryStage = (Stage) exitGameButton.getScene().getWindow();
                if (primaryStage != null) {
                    primaryStage.setOnCloseRequest(this::exitGame);
                }
            });
        }
    }

    private void updateUIBasedOnValidation(UsernameValidator.@NotNull ValidationResult result) {
        boolean isValid = result.isValid();
        newGameButton.setDisable(!isValid);
        loadGameButton.setDisable(!isValid);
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
    public void onNewGame() {
        client.setPlayer(new User(usernameField.getText()));
        client.getPlayer().setMaster(true);
        client.sendMessages("CREATELOBBY", client.getPlayer());
    }

    @FXML
    public void onJoinNewGame() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Join Game");
        dialog.setHeaderText("Join an existing game lobby");

        // Create the custom dialog pane
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-overlay");
        dialogPane.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/StartScreen.css")).toExternalForm());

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
        joinButton.getStyleClass().add("menu-button");
        Node cancelButton = dialogPane.lookupButton(cancelButtonType);
        cancelButton.getStyleClass().add("menu-button");

        // Add validation listener to the input field
        codeField.textProperty().addListener((observable, oldValue, newValue) -> {
            // Only allow letters and limit to 5 characters
            if (!newValue.matches("[a-zA-Z]*")) {
                codeField.setText(newValue.replaceAll("[^a-zA-Z]", ""));
            }
            if (newValue.length() > 5) {
                codeField.setText(oldValue);
            }

            // Enable/disable join button based on input validity
            boolean isValid = newValue.length() == 5;
            joinButton.setDisable(!isValid);

            // Show/hide error message
            errorLabel.setVisible(!isValid && !newValue.isEmpty());
            errorLabel.setManaged(!isValid && !newValue.isEmpty());
            errorLabel.setText("Please enter exactly 5 letters");
        });

        // Initially disable the join button
        joinButton.setDisable(true);

        // Convert the result to uppercase when dialog is closed
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == joinButtonType) {
                return codeField.getText().toUpperCase();
            }
            return null;
        });

        // Show dialog and handle result
        dialog.showAndWait().ifPresent(result -> {
            client.sendMessages("JOINNEWLOBBY", usernameField.getText(), result);
        });
    }

    public void onLoadGame(@NotNull ActionEvent event) {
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

    public void onJoinLoadGame(ActionEvent actionEvent) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Join Game");
        dialog.setHeaderText("Join an existing game lobby");

        // Create the custom dialog pane
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-overlay");
        dialogPane.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/StartScreen.css")).toExternalForm());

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
        joinButton.getStyleClass().add("menu-button");
        Node cancelButton = dialogPane.lookupButton(cancelButtonType);
        cancelButton.getStyleClass().add("menu-button");

        // Add validation listener to the input field
        codeField.textProperty().addListener((observable, oldValue, newValue) -> {
            // Only allow letters and limit to 5 characters
            if (!newValue.matches("[a-zA-Z]*")) {
                codeField.setText(newValue.replaceAll("[^a-zA-Z]", ""));
            }
            if (newValue.length() > 5) {
                codeField.setText(oldValue);
            }

            // Enable/disable join button based on input validity
            boolean isValid = newValue.length() == 5;
            joinButton.setDisable(!isValid);

            // Show/hide error message
            errorLabel.setVisible(!isValid && !newValue.isEmpty());
            errorLabel.setManaged(!isValid && !newValue.isEmpty());
            errorLabel.setText("Please enter exactly 5 letters");
        });

        // Initially disable the join button
        joinButton.setDisable(true);

        // Convert the result to uppercase when dialog is closed
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == joinButtonType) {
                return codeField.getText().toUpperCase();
            }
            return null;
        });

        // Show dialog and handle result
        dialog.showAndWait().ifPresent(result -> {
            client.sendMessages("JOINLOADLOBBY", result);
        });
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
