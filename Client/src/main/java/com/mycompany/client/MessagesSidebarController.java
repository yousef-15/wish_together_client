
package com.mycompany.client;

import Interface.ChatSelectionListener;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;

public class MessagesSidebarController implements Initializable {

    @FXML private VBox giftChatList;
    @FXML private VBox conversationList;

    private ChatSelectionListener selectionListener;

    private static final String FXML_PATH =
            "/com/mycompany/client/fxml/";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setChatSelectionListener(
            ChatSelectionListener listener
    ) {
        this.selectionListener = listener;
    }

    public void addConversation(int chatId,String name, Image avatar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            FXML_PATH + "ConversationItem.fxml"
                    )
            );

            Parent item = loader.load();

            ConversationItemController controller = loader.getController();

            controller.setConversation(chatId,
                    name,
                    avatar,
                    (selectedChatId,selectedName) -> {
                        if (selectionListener != null) {
                            selectionListener.onChatSelected(
                                   selectedChatId ,selectedName, false
                            );
                        }
                    }
            );

            conversationList.getChildren().add(item);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void addGiftChat(int chatId,String name, String productImage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            FXML_PATH + "GiftChatItem.fxml"
                    )
            );

            Parent item = loader.load();

            GiftChatItemController controller = loader.getController();

            controller.setGiftChat(
                    chatId,
                    name,
                    productImage,
                    (selectedChatId, selectedName) -> {
                        if (selectionListener != null) {
                            selectionListener.onChatSelected(
                                    selectedChatId, selectedName, true
                            );
                        }
                    }
            );

            giftChatList.getChildren().add(item);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
