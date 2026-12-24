
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ChatHeaderController implements Initializable {

    @FXML private ImageView contactAvatar;
    @FXML private Label contactNameLabel;
    @FXML private Label contactStatusLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setContact(
            String name,
            String status,
            Image avatar
    ) {
        contactNameLabel.setText(name);
        contactStatusLabel.setText(status);

        if (avatar != null) {
            contactAvatar.setImage(avatar);
        }
    }
}
