package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ChatHeaderController implements Initializable {

    @FXML
    private ImageView contactAvatar;
    @FXML
    private Label contactNameLabel;
    @FXML
    private Label contactStatusLabel;
    @FXML
    private Label initialsLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        contactAvatar.setVisible(false);
        contactAvatar.setManaged(false);

        initialsLabel.setVisible(false);
        initialsLabel.setManaged(false);
    }

    public void setContact(
            String name,
            String status,
            Image avatar
    ) {
        contactNameLabel.setText(name);
        contactStatusLabel.setText(status);

        String initials = "?";

        if (name != null && !name.isBlank()) {
            String trimmedName = name.trim();

            initials = trimmedName.substring(
                    0,
                    Math.min(2, trimmedName.length())
            ).toUpperCase();
        }

        if (avatar != null) {

            contactAvatar.setImage(avatar);
            contactAvatar.setVisible(true);
            contactAvatar.setManaged(true);

            initialsLabel.setVisible(false);
            initialsLabel.setManaged(false);

        } else {

            contactAvatar.setImage(null);
            contactAvatar.setVisible(false);
            contactAvatar.setManaged(false);

            initialsLabel.setText(initials);
            initialsLabel.setVisible(true);
            initialsLabel.setManaged(true);
        }
    }
}
