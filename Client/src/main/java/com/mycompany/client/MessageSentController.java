
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

public class MessageSentController implements Initializable {

    @FXML private Label messageLabel;
    @FXML private Label timeLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setMessage(String message, String time) {
        messageLabel.setText(message);
        timeLabel.setText(time);
    }
}
