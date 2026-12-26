package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MessageReceivedController implements Initializable {

    @FXML
    private ImageView avatarImage;
    @FXML
    private Label messageLabel;
    @FXML
    private Label timeLabel;
    @FXML
    private Label initialsLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        avatarImage.setVisible(false);
        avatarImage.setManaged(false);
        initialsLabel.setVisible(false);
        initialsLabel.setManaged(false);
    }

    public void setMessage(String message, String time, Image avatar, String senderName){
        messageLabel.setText(message);
        timeLabel.setText(time);

        String initials = senderName == null || senderName.isBlank()
                ? "?"
                : senderName.trim()
                        .substring(0, Math.min(2, senderName.trim().length()))
                        .toUpperCase();

        initialsLabel.setText(initials);

        if (avatar != null && !avatar.isError()) {
            avatarImage.setImage(avatar);
            avatarImage.setVisible(true);
            avatarImage.setManaged(true);

            initialsLabel.setVisible(false);
            initialsLabel.setManaged(false);

        } else {
            avatarImage.setImage(null);
            avatarImage.setVisible(false);
            avatarImage.setManaged(false);

            initialsLabel.setVisible(true);
            initialsLabel.setManaged(true);
        }
    }
}
