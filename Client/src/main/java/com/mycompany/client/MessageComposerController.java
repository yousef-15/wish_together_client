
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class MessageComposerController implements Initializable {

    @FXML private HBox attachmentBar;
    @FXML private Label attachmentLabel;
    @FXML private Button removeAttachmentButton;
    @FXML private Button attachButton;
    @FXML private TextField messageField;
    @FXML private Button sendButton;

    private Consumer<String> onSend;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        sendButton.setOnAction(event -> send());

        messageField.setOnAction(event -> send());
    }

    public void setOnSend(Consumer<String> callback) {
        onSend = callback;
    }

    private void send() {
        String message = messageField.getText().trim();

        if (message.isEmpty() || onSend == null) {
            return;
        }

        onSend.accept(message);

        messageField.clear();
    }
}
