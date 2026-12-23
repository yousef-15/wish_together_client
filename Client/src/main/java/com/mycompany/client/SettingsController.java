package com.mycompany.client;

import Session.ClientSession;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.UserProfile;

public class SettingsController implements Initializable {

    @FXML
    private StackPane preview;
    @FXML
    private Label initialsLabel;
    @FXML
    private Button chooseButton;
    @FXML
    private Button saveButton;
    @FXML
    private Label statusLabel;

    private byte[] chosen;
    private Consumer<byte[]> onPictureChanged;

    public void setOnPictureChanged(Consumer<byte[]> action) {
        onPictureChanged = action;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String name = ClientSession.getCurrentUser().getUsername();
        initialsLabel.setText(name.substring(0, Math.min(2, name.length())).toUpperCase());

        send(new Request("GetProfile", null), response -> {
            if ("PROFILE_SUCCESS".equals(response.getStatus()) && chosen == null) {
                byte[] current = ((UserProfile) response.getData()).getPicture();
                if (current != null) {
                    show(current);
                }
            }
        });
    }

    @FXML
    private void onChoose() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(chooseButton.getScene().getWindow());

        if (file == null) {
            return;
        }
        if (file.length() > 5 * 1024 * 1024) {
            statusLabel.setText("That picture is larger than 5 MB.");
            return;
        }

        try {
            byte[] data = Files.readAllBytes(file.toPath());
            if (new Image(new ByteArrayInputStream(data)).isError()) {
                statusLabel.setText("That file is not a readable picture.");
                return;
            }
            chosen = data;
            show(data);
            saveButton.setDisable(false);
            statusLabel.setText("Click Save picture to keep it.");
        } catch (IOException ex) {
            statusLabel.setText("Could not read that file.");
        }
    }

    @FXML
    private void onSave() {
        byte[] data = chosen;
        saveButton.setDisable(true);
        chooseButton.setDisable(true);
        statusLabel.setText("Saving...");

        send(new Request("UploadPicture", data), response -> {
            chooseButton.setDisable(false);
            if (!"PICTURE_SAVED".equals(response.getStatus())) {
                saveButton.setDisable(false);
                statusLabel.setText("Could not save the picture.");
                return;
            }
            statusLabel.setText("Picture saved.");
            if (onPictureChanged != null) {
                onPictureChanged.accept(data);
            }
        });
    }

    private void show(byte[] data) {
        preview.getChildren().setAll(ProfileController.circle(data, 100));
    }

    private void send(Request request, Consumer<Response> onReply) {
        new Thread(() -> {
            Response reply;
            try {
                reply = ClientSession.getConnection().sendRequest(request);
            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                reply = new Response("CONNECTION_FAILED", null);
            }
            Response result = reply;
            Platform.runLater(() -> onReply.accept(result));
        }).start();
    }
}
