package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ConversationItemController implements Initializable {

    @FXML
    private Button conversationButton;
    @FXML
    private ImageView contactAvatar;

    private String conversationName;
    private BiConsumer<Integer,String> onClick;
    private int chatId = -1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setConversation(
            int chatId,
            String name,
            Image avatar,
            BiConsumer<Integer,String> onClick
    ) {
        this.chatId = chatId;
        this.onClick = onClick;
        conversationName = name;

        conversationButton.setText(name);

        if (avatar != null) {
            contactAvatar.setImage(avatar);
        }

        conversationButton.setOnAction(event -> {
            onClick.accept(chatId,conversationName);
        });
    }

    @FXML
    private void onConversationClicked() {
        if (onClick != null) {
            onClick.accept(chatId, conversationName);
        }
    }
}
