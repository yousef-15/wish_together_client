package com.mycompany.client;

import ClientClasses.ClientConnection;
import Interface.MessageListener;
import Session.ClientSession;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import sharedClasses.ConversationInfo;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import sharedClasses.ChatMessages;
import sharedClasses.Response;
import sharedClasses.SendMessageRequest;

public class MessagesController implements Initializable, MessageListener {

    @FXML
    private VBox root;
    @FXML
    private VBox sidebarContainer;
    @FXML
    private VBox chatHeaderContainer;
    @FXML
    private Label secretNotice;
    @FXML
    private ScrollPane messageScroll;
    @FXML
    private VBox messageList;
    @FXML
    private VBox composerContainer;

    private MessagesSidebarController sidebarController;
    private ChatHeaderController headerController;
    private MessageComposerController composerController;

    private int currentChatId = -1;

    private String currentChatName;
    private boolean currentChatSecret;
    private ClientConnection connection;
    private final Map<Integer, Image> chatAvatars = new HashMap<>();
    private final Map<Integer, Boolean> chatOnlineStatus = new HashMap<>();

    private static final String FXML_PATH
            = "/com/mycompany/client/fxml/";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        connection = ClientSession.getConnection();

        if (connection != null) {
            connection.setMessageListener(this);
        }
        loadSidebar();
        loadHeader();
        loadComposer();
        System.out.println("Calling loadConversations...");
        loadConversations();
    }

    private void loadSidebar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH + "MessagesSidebar.fxml")
            );

            Parent sidebar = loader.load();
            sidebarController = loader.getController();

            sidebarController.setChatSelectionListener(
                    this::openChat
            );

            sidebarContainer.getChildren().setAll(sidebar);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadHeader() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH + "ChatHeader.fxml")
            );

            Parent header = loader.load();
            headerController = loader.getController();

            chatHeaderContainer.getChildren().setAll(header);
            chatHeaderContainer.setVisible(false);
            chatHeaderContainer.setManaged(false);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadComposer() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH + "MessageComposer.fxml")
            );

            Parent composer = loader.load();
            composerController = loader.getController();

            composerController.setOnSend(this::sendMessage);

            composerContainer.getChildren().setAll(composer);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void openChat(int chatId, String chatName, boolean secret) {

        currentChatId = chatId;
        currentChatName = chatName;
        currentChatSecret = secret;

        Image avatar = chatAvatars.get(chatId);

        boolean online = chatOnlineStatus.getOrDefault(chatId, false);

        headerController.setContact(
                chatName,
                online ? "Online" : "Offline",
                avatar
        );

        chatHeaderContainer.setVisible(true);
        chatHeaderContainer.setManaged(true);

        secretNotice.setVisible(secret);
        secretNotice.setManaged(secret);

        messageList.getChildren().clear();

        loadMessages(chatId);
    }

    private void sendMessage(String message) {

        if (currentChatId == -1 || message == null || message.isBlank()) {
            return;
        }

        if (connection == null || !connection.isConnected()) {
            System.out.println("Not connected to server.");
            return;
        }

        SendMessageRequest request
                = new SendMessageRequest(currentChatId, message);

        CompletableFuture<Response> future
                = connection.sendRequest("SEND_MESSAGE", request);

        future.thenAccept(response -> {

            Platform.runLater(() -> {

                if ("MESSAGE_SENT".equals(response.getStatus())) {

                    ChatMessages sentMessage
                            = (ChatMessages) response.getData();

                    addSentMessage(
                            sentMessage.getMessageText(),
                            sentMessage.getSentAt() == null
                            ? "Now"
                            : sentMessage.getSentAt().toString()
                    );

                } else {
                    System.out.println(
                            "Message failed: " + response.getStatus()
                    );
                }
            });

        }).exceptionally(ex -> {
            ex.printStackTrace();
            return null;
        });
    }

    @Override
    public void onMessageReceived(ChatMessages message) {

        Platform.runLater(() -> {

            if (message.getChatId() == currentChatId) {

                Image senderAvatar = chatAvatars.get(currentChatId);

                addReceivedMessage(
                        message.getMessageText(),
                        message.getSentAt() == null
                        ? "Now"
                        : message.getSentAt().toString(),
                        senderAvatar
                );
            }
        });
    }

    public void addSentMessage(String message, String time) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH + "MessageSent.fxml")
            );

            Parent bubble = loader.load();

            MessageSentController controller = loader.getController();
            controller.setMessage(message, time);

            messageList.getChildren().add(bubble);
            scrollToBottom();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void addReceivedMessage(
            String message,
            String time,
            Image avatar
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH + "MessageReceived.fxml")
            );

            Parent bubble = loader.load();

            MessageReceivedController controller = loader.getController();
            controller.setMessage(message, time, avatar);

            messageList.getChildren().add(bubble);
            scrollToBottom();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void scrollToBottom() {
        messageScroll.layout();
        messageScroll.setVvalue(1.0);
    }

    // Call these when you retrieve conversations from the server.
    public void addConversation(int chatId, String name, Image avatar) {
        if (sidebarController != null) {
            sidebarController.addConversation(chatId, name, avatar);
        }
    }

    public void addGiftChat(int chatId, String name, Image productImage) {
        if (sidebarController != null) {
            sidebarController.addGiftChat(chatId, name, productImage);
        }
    }

    private void loadConversations() {

        if (connection == null || !connection.isConnected()) {
            System.out.println("Not connected to server.");
            return;
        }
        System.out.println("loadConversations() called!");

        connection.sendRequest("Get_Conversations", null)
                .thenAccept(response -> {

                    if (!"CONVERSATIONS_LOADED".equals(response.getStatus())) {
                        System.out.println(
                                "Could not load conversations: "
                                + response.getStatus()
                        );
                        return;
                    }

                    if (!(response.getData() instanceof List<?>)) {
                        System.out.println("Invalid conversations response.");
                        return;
                    }

                    List<?> data = (List<?>) response.getData();

                    Platform.runLater(() -> {

                        for (Object item : data) {

                            if (!(item instanceof ConversationInfo)) {
                                continue;
                            }

                            ConversationInfo conversation
                                    = (ConversationInfo) item;

                            Image avatar = null;

                            String imageUrl
                                    = conversation.getProfilePicture();

                            if (imageUrl != null && !imageUrl.isBlank()) {
                                avatar = new Image(imageUrl, true);
                            }

                            // Remember the avatar and online status.
                            chatAvatars.put(
                                    conversation.getChatId(),
                                    avatar
                            );

                            chatOnlineStatus.put(
                                    conversation.getChatId(),
                                    conversation.isOnline()
                            );

                            addConversation(
                                    conversation.getChatId(),
                                    conversation.getFriendName(),
                                    avatar
                            );
                        }
                    });

                }).exceptionally(ex -> {
            ex.printStackTrace();
            return null;
        });
    }

    private void loadMessages(int chatId) {

        if (connection == null || !connection.isConnected()) {
            System.out.println("Not connected to server.");
            return;
        }

        connection.sendRequest("GET_MESSAGES", chatId)
                .thenAccept(response -> Platform.runLater(() -> {

                    // The user may have opened another chat meanwhile
                    if (chatId != currentChatId) {
                        return;
                    }

                    if (!"MESSAGES_LOADED".equals(response.getStatus())) {
                        System.out.println(
                                "Could not load messages: " + response.getStatus());
                        return;
                    }

                    // Avoids duplicates of messages that arrived while loading
                    messageList.getChildren().clear();

                    int myId = ClientSession.getCurrentUser().getUserId();

                    for (Object item : (List<?>) response.getData()) {
                        ChatMessages message = (ChatMessages) item;
                        String time = message.getSentAt() == null
                                ? ""
                                : message.getSentAt().toString();

                        if (message.getSenderId() == myId) {
                            addSentMessage(message.getMessageText(), time);
                        } else {
                            addReceivedMessage(message.getMessageText(), time,
                                    chatAvatars.get(chatId));
                        }
                    }
                }))
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return null;
                });
    }
}
