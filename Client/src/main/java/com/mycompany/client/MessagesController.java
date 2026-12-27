package com.mycompany.client;

import ClientClasses.ClientConnection;
import Interface.MessageListener;
import Session.ClientSession;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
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
import sharedClasses.Product;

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
    private final Map<Integer, Image> userAvatars = new HashMap<>();
    private final Map<Integer, String> chatOwners = new HashMap<>();

    private int currentChatId = -1;

    private String currentChatName;
    private boolean currentChatSecret;
    private ClientConnection connection;
    private final Map<Integer, Image> chatAvatars = new HashMap<>();
    private final Map<Integer, Boolean> chatOnlineStatus = new HashMap<>();
    // to check if the chat loaded and prevent from load it again
    private final List<Integer> loadedGiftChatIds = new ArrayList<>();
    private final Map<Integer, String> userNames = new HashMap<>();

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
        loadGiftChats();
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
                secret ? "" : (online ? "Online" : "Offline"),
                avatar
        );

        chatHeaderContainer.setVisible(true);
        chatHeaderContainer.setManaged(true);

        secretNotice.setVisible(secret);
        secretNotice.setManaged(secret);
        showSecretNotice(chatId);

        messageList.getChildren().clear();

        if (secret) {
            loadChatParticipants(chatId);
        } else {
            loadMessages(chatId);
        }
    }

    private void showSecretNotice(int chatId) {
        String owner = chatOwners.getOrDefault(chatId, "The wishlist owner");
        secretNotice.setText("Only contributors can join. "
                + owner + " can’t see this chat.");
    }

    private void sendMessage(String message) {

        if (currentChatId == -1 || message == null || message.isBlank()) {
            return;
        }

        if (connection == null || !connection.isConnected()) {
            System.out.println("Not connected to server.");
            return;
        }

        // Remember which chat this message belongs to.
        int chatId = currentChatId;
        SendMessageRequest request
                = new SendMessageRequest(currentChatId, message);

        CompletableFuture<Response> future
                = connection.sendRequest("SEND_MESSAGE", request);

        future.thenAccept(response -> {

            Platform.runLater(() -> {
                // Don't display a response in a different chat.
                if (chatId != currentChatId) {
                    return;
                }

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

                Image senderAvatar;
                String senderName;

                if (currentChatSecret) {
                    senderAvatar = userAvatars.get(message.getSenderId());
                    senderName = userNames.get(message.getSenderId());
                } else {
                    senderAvatar = chatAvatars.get(currentChatId);
                    senderName = currentChatName;
                }

                addReceivedMessage(
                        message.getMessageText(),
                        message.getSentAt() == null
                        ? "Now"
                        : message.getSentAt().toString(),
                        senderAvatar,
                        senderName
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
            Image avatar,
            String senderName
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH + "MessageReceived.fxml")
            );

            Parent bubble = loader.load();

            MessageReceivedController controller = loader.getController();
            controller.setMessage(message, time, avatar, senderName);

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

    public void addGiftChat(int chatId, String name, String imagePath) {
        if (sidebarController == null
                || loadedGiftChatIds.contains(chatId)) {
            return;
        }

        loadedGiftChatIds.add(chatId);

        sidebarController.addGiftChat(chatId, name, imagePath);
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

                            Image avatar = loadImage(conversation.getProfilePicture());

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
                            Image senderAvatar;
                            String senderName;

                            if (currentChatSecret) {
                                senderAvatar = userAvatars.get(message.getSenderId());
                                senderName = userNames.get(message.getSenderId());
                            } else {
                                senderAvatar = chatAvatars.get(chatId);
                                senderName = currentChatName;
                            }

                            addReceivedMessage(
                                    message.getMessageText(),
                                    time,
                                    senderAvatar,
                                    senderName
                            );
                        }
                    }
                }))
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return null;
                });
    }

    public void openGiftChat(int chatId, Product product) {
        Image productImage = loadImage(product.getImagePath());

        chatAvatars.put(chatId, productImage);
        chatOnlineStatus.put(chatId, false);

        addGiftChat(chatId, product.getName(), product.getImagePath());

        // Open the new secret group immediately.
        openChat(chatId, product.getName(), true);
    }

    private void loadGiftChats() {

        if (connection == null || !connection.isConnected()) {
            System.out.println("Not connected to server.");
            return;
        }

        connection.sendRequest("Get_Gift_Chats", null)
                .thenAccept(response -> {

                    if (!"GIFT_CHATS_LOADED".equals(response.getStatus())) {
                        System.out.println(
                                "Could not load gift chats: "
                                + response.getStatus()
                        );
                        return;
                    }

                    if (!(response.getData() instanceof List<?>)) {
                        System.out.println("Invalid gift chats response.");
                        return;
                    }

                    List<?> giftChats = (List<?>) response.getData();

                    Platform.runLater(() -> {

                        for (Object item : giftChats) {

                            HashMap<?, ?> chat = (HashMap<?, ?>) item;

                            int chatId = (Integer) chat.get("chatId");
                            String productName = (String) chat.get("productName");
                            String imagePath = (String) chat.get("imagePath");
                            Image productImage = loadImage(imagePath);

                            chatAvatars.put(chatId, productImage);

                            addGiftChat(chatId, productName, imagePath);
                            chatOwners.put(chatId, (String) chat.get("ownerName"));

                            if (chatId == currentChatId) {
                                showSecretNotice(chatId);   // the chat was opened before the name arrived
                            }
                        }
                    });

                }).exceptionally(ex -> {
            ex.printStackTrace();
            return null;
        });
    }

    private void loadChatParticipants(int chatId) {

        HashMap<String, Object> data = new HashMap<>();
        data.put("chatId", chatId);

        connection.sendRequest("Get_Chat_Participants", data)
                .thenAccept(response -> {

                    if (!"CHAT_PARTICIPANTS_LOADED".equals(response.getStatus())) {
                        System.out.println("Could not load chat participants.");
                        return;
                    }

                    List<?> participants = (List<?>) response.getData();

                    Platform.runLater(() -> {

                        if (currentChatId != chatId) {
                            return;
                        }

                        for (Object item : participants) {

                            HashMap<?, ?> participant = (HashMap<?, ?>) item;

                            int userId = (Integer) participant.get("userId");
                            String username = (String) participant.get("username");

                            userNames.put(userId, username);

                            Object pictureData = participant.get("profilePicture");

                            if (pictureData instanceof byte[]) {

                                byte[] pictureBytes = (byte[]) pictureData;

                                if (pictureBytes.length > 0) {

                                    Image avatar = new Image(
                                            new ByteArrayInputStream(pictureBytes)
                                    );

                                    if (!avatar.isError()) {
                                        userAvatars.put(userId, avatar);
                                    }
                                }
                            }
                        }

                        // Now load messages with the correct avatars available.
                        loadMessages(chatId);
                    });

                }).exceptionally(ex -> {
            ex.printStackTrace();
            return null;
        });
    }

    private Image loadImage(Object imageData) {

        if (imageData == null) {
            return null;
        }

        try {
            // Image received as bytes from the server
            if (imageData instanceof byte[]) {

                byte[] imageBytes = (byte[]) imageData;

                if (imageBytes.length == 0) {
                    return null;
                }

                Image image = new Image(
                        new ByteArrayInputStream(imageBytes)
                );

                return image.isError() ? null : image;
            }

            // Image received as a String (URL or local file path)
            if (imageData instanceof String) {

                String imagePath = (String) imageData;

                if (imagePath.isBlank()) {
                    return null;
                }

                File imageFile = new File(imagePath);

                if (imageFile.exists()) {
                    Image image = new Image(
                            imageFile.toURI().toString(),
                            true
                    );

                    return image;
                }

                // Only works if this is a valid, accessible URL
                if (imagePath.startsWith("http://")
                        || imagePath.startsWith("https://")
                        || imagePath.startsWith("file:/")) {

                    return new Image(imagePath, true);
                }
            }

        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid image path or image data: " + ex.getMessage());
        }

        return null;
    }
}
