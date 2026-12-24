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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setMessage(
            String message,
            String time,
            Image avatar
    ) {
        messageLabel.setText(message);
        timeLabel.setText(time);

        avatarImage.setImage(avatar);
        avatarImage.setVisible(avatar != null);
        avatarImage.setManaged(avatar != null);
    }
}
