package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ConversationItemController implements Initializable {

    @FXML
    private Button conversationButton;
    @FXML
    private ImageView contactAvatar;
    @FXML
    private Label initialsLabel;

    private String conversationName;
    private BiConsumer<Integer, String> onClick;
    private int chatId = -1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        contactAvatar.setVisible(false);
        contactAvatar.setManaged(false);

        initialsLabel.setVisible(false);
        initialsLabel.setManaged(false);
    }

    public void setConversation(
            int chatId,
            String name,
            Image avatar,
            BiConsumer<Integer, String> onClick
    ) {
        this.chatId = chatId;
        this.onClick = onClick;
        conversationName = name;

        conversationButton.setText(name);

        if (avatar != null) {
            contactAvatar.setImage(avatar);
            contactAvatar.setVisible(true);
            contactAvatar.setManaged(true);
        } else {
            contactAvatar.setVisible(false);
            contactAvatar.setManaged(false);

            initialsLabel.setText(getInitials(name));
            initialsLabel.setVisible(true);
            initialsLabel.setManaged(true);
        }

        conversationButton.setOnAction(event -> {
            onClick.accept(chatId, conversationName);
        });
    }

    @FXML
    private void onConversationClicked() {
        if (onClick != null) {
            onClick.accept(chatId, conversationName);
        }
    }

    private String getInitials(String username) {
        if (username == null || username.isBlank()) {
            return "?";
        }

        String cleanName = username.trim();

        return cleanName.substring(0, Math.min(2, cleanName.length()))
                .toUpperCase();
    }
}
