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

public class GiftChatItemController implements Initializable {

    @FXML
    private Button giftChatButton;
    @FXML
    private ImageView productImage;
    @FXML
    private Label productName;

    private String chatName;
    private int chatId = -1;
    private BiConsumer<Integer, String> onClick;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setGiftChat(
            int chatId,
            String name,
            String imagePath,
            BiConsumer<Integer, String> onClick
    ) {
        this.chatId = chatId;
        chatName = name;
        this.onClick = onClick;

        productName.setText(name);

        if (imagePath != null && !imagePath.isBlank()) {
            ImageFill.load(productImage, imagePath, 48, 48);
        }

        giftChatButton.setOnAction(event -> {
            onClick.accept(chatId, chatName);
        });
    }

    @FXML
    public void ongiftChatButtonClicked() {
        if (onClick != null) {
            onClick.accept(chatId, chatName);
        }
    }
}
