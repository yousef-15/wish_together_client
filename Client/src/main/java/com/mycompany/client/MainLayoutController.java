package com.mycompany.client;

import Navigate.NavigateHelper;
import Session.ClientSession;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import sharedClasses.Product;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.User;
import sharedClasses.UserProfile;

public class MainLayoutController implements Initializable {

    @FXML
    private StackPane rootPane;
    @FXML
    private Button productsButton;
    @FXML
    private Button wishlistButton;
    @FXML
    private Button friendsButton;
    @FXML
    private Button messagesButton;
    @FXML
    private Button notificationsButton;
    @FXML
    private Button profileButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Label pageTitleLabel;
    @FXML
    private MenuButton accountMenu;
    @FXML
    private ImageView headerAvatar;
    @FXML
    private MenuItem menuProfileItem;
    @FXML
    private MenuItem menuLogoutItem;
    @FXML
    private StackPane contentArea;
    @FXML
    private Label toastLabel;
    @FXML
    private Label avatarInitials;
    @FXML
    private Label notificationBadge;

    private Timeline badgeTimer;

    /**
     * Initializes the controller class.
     */
    private void setAvatarInitials(String username) {

        if (username == null || username.trim().isEmpty()) {
            avatarInitials.setText("US");
            return;
        }

        username = username.trim();

        String initials = username.substring(
                0,
                Math.min(2, username.length())
        ).toUpperCase();

        avatarInitials.setText(initials);
    }

    private void logout() {

        if (badgeTimer != null) {
            badgeTimer.stop();
        }
        ClientSession.logout();

        NavigateHelper.navigate(
                rootPane,
                "/com/mycompany/client/fxml/SignIn.fxml"
        );
    }

    private void setActiveButton(Button selectedButton) {

        Button[] buttons = {
            productsButton,
            wishlistButton,
            friendsButton,
            messagesButton,
            notificationsButton,
            profileButton
        };

        for (Button button : buttons) {
            button.getStyleClass().remove("nav-active");

            if (!button.getStyleClass().contains("nav")) {
                button.getStyleClass().add("nav");
            }
        }

        // Settings has no sidebar button
        if (selectedButton != null) {
            selectedButton.getStyleClass().remove("nav");
            selectedButton.getStyleClass().add("nav-active");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User currentUser = ClientSession.getCurrentUser();

        if (currentUser != null) {

            accountMenu.setText(currentUser.getUsername());

            String imagePath = currentUser.getProfilePicture();
            
            // Stays null if the saved path is empty or wrong
            Image image = null;
            if (imagePath != null && !imagePath.isBlank()) {
                try {
                    java.io.File file = new java.io.File(imagePath);
                    image = new Image(file.exists()
                            ? file.toURI().toString() : imagePath, true);
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid picture path: " + imagePath);
                }
            }

            if (image == null) {

                setAvatarInitials(currentUser.getUsername());

                headerAvatar.setVisible(false);
                avatarInitials.setVisible(true);

            } else {

                image.errorProperty().addListener((obs, oldValue, newValue) -> {
                    if (newValue) {
                        System.out.println("Failed to load profile picture");

                        setAvatarInitials(currentUser.getUsername());
                        headerAvatar.setVisible(false);
                        avatarInitials.setVisible(true);
                    }
                });

                headerAvatar.setImage(image);
                headerAvatar.setVisible(true);
                avatarInitials.setVisible(false);
            }
            

            // Show initials when there is no profile picture
            setAvatarInitials(currentUser.getUsername());
            loadHeaderPicture();

            // The server cannot push, so ask for the unread count regularly
            refreshBadge();
            badgeTimer = new Timeline(new KeyFrame(Duration.seconds(10), e -> refreshBadge()));
            badgeTimer.setCycleCount(Timeline.INDEFINITE);
            badgeTimer.play();
        }

        // My Wishlist is the first page after signing in
        openWishlist();
    }

    @FXML
    private void OnProduct(ActionEvent event) {
        openProducts();
    }

    @FXML
    private void Onwishlist(ActionEvent event) {
        openWishlist();
    }

    private void openProducts() {
        ProductsController products = loadPage(
                "Products",
                "/com/mycompany/client/fxml/Products.fxml",
                productsButton
        );
        if (products != null) {
            products.setOnOpenWishlist(this::openWishlist);
        }
    }

    private MyWishlistController openWishlist() {
        MyWishlistController wishlist = loadPage(
                "My Wishlist",
                "/com/mycompany/client/fxml/MyWishlist.fxml",
                wishlistButton
        );
        if (wishlist != null) {
            wishlist.setOnBrowse(this::openProducts);
        }
        return wishlist;
    }

    @FXML
    private void onFriend(ActionEvent event) {
        loadPage("Friends", "/com/mycompany/client/fxml/Friends.fxml", friendsButton);
        openFriends();
    }

    private FriendsController openFriends() {
        FriendsController friends = loadPage(
                "Friends",
                "/com/mycompany/client/fxml/Friends.fxml",
                friendsButton
        );
        if (friends != null) {
            friends.setNavigation(this::openFriendWishlist, this::openMessages);
        }
        return friends;
    }

    private void openFindPeople() {
        FriendsController friends = openFriends();
        if (friends != null) {
            friends.showFindPeople("You don't have friends yet. Search for people to add.");
        }
    }

    private void openFriendWishlist(User friend) {
        FriendWishlistController page = loadPage(
                "Friend Wishlist",
                "/com/mycompany/client/fxml/FriendWishlist.fxml",
                friendsButton
        );
        if (page != null) {
            page.show(friend, this::openFriends, this::openMessages,
                    item -> openContribution(friend, item.getItemId()));
        }
    }

    private void openContribution(User friend, int itemId) {
        ContributeController page = loadPage(
                "Contributions",
                "/com/mycompany/client/fxml/Contribute.fxml",
                friendsButton
        );
        if (page != null) {
            page.show(friend, itemId, () -> openFriendWishlist(friend), (chatId, product) -> openGiftChat(chatId, product));
        }
    }

    private void openMessages() {
        loadPage(
                "Messages",
                "/com/mycompany/client/fxml/Messages.fxml",
                messagesButton
        );
    }

    @FXML
    private void Onmessage(ActionEvent event) {
        openMessages();
    }

    @FXML
    private void onNof(ActionEvent event) {
        openNotifications();
    }

    private void openNotifications() {
        NotificationsController page = loadPage(
                "Notifications",
                "/com/mycompany/client/fxml/Notifications.fxml",
                notificationsButton
        );
        if (page != null) {
            page.setNavigation(this::openOwnGift, this::openContribution,
                    this::openCelebration, this::openFriendRequests,
                    this::openFriends, this::refreshBadge);
        }
    }

    private void openOwnGift(int itemId) {
        MyWishlistController wishlist = openWishlist();
        if (wishlist != null) {
            wishlist.highlight(itemId);
        }
    }

    private void openCelebration(java.util.HashMap<?, ?> data) {
        CelebrationController page = loadPage(
                "Celebration",
                "/com/mycompany/client/fxml/Celebration.fxml",
                notificationsButton
        );
        if (page != null) {
            page.show((String) data.get("giftName"), (List<?>) data.get("contributors"),
                    () -> openOwnGift((Integer) data.get("itemId")));
        }
    }

    private void openFriendRequests() {
        FriendsController friends = openFriends();
        if (friends != null) {
            friends.showRequestsTab();
        }
    }

    private void refreshBadge() {
        if (!ClientSession.isLoggedIn()) {
            return;
        }

        ClientSession.getConnection()
                .sendRequest("GetUnreadFriendCount", null)
                .thenAccept(response -> {
                    if ("UNREAD_FRIEND_COUNT".equals(response.getStatus())) {

                        int count = (Integer) response.getData();

                        Platform.runLater(() -> {
                            notificationBadge.setText(String.valueOf(count));
                            notificationBadge.setVisible(count > 0);
                        });
                    }
                })
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return null;
                });
    }

    @FXML
    private void OnProfile(ActionEvent event) {
        openProfile();
    }

    @FXML
    private void OnLogout(ActionEvent event) {
        logout();
    }

    @FXML
    private void onMenuLogout(ActionEvent event) {
        logout();
    }

    @FXML
    private void onProfileClick(ActionEvent event) {
        openProfile();
    }

    @FXML
    private void onSettingsClick(ActionEvent event) {
        SettingsController settings = loadPage(
                "Settings",
                "/com/mycompany/client/fxml/Settings.fxml",
                null
        );
        if (settings != null) {
            settings.setOnPictureChanged(this::showHeaderPicture);
        }
    }

    private void showHeaderPicture(byte[] data) {
        headerAvatar.setImage(new Image(new ByteArrayInputStream(data)));
        headerAvatar.setVisible(true);
        avatarInitials.setVisible(false);
    }

    private void loadHeaderPicture() {
        ClientSession.getConnection()
                .sendRequest("GetProfile", null)
                .thenAccept(response -> {

                    if ("PROFILE_SUCCESS".equals(response.getStatus())) {

                        byte[] data = ((UserProfile) response.getData()).getPicture();

                        if (data != null) {
                            Platform.runLater(() -> showHeaderPicture(data));
                        }
                    }
                })
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return null;
                });
    }

    private void openProfile() {
        ProfileController profile = loadPage(
                "Profile",
                "/com/mycompany/client/fxml/Profile.fxml",
                profileButton
        );
        if (profile != null) {
            profile.setNavigation(this::openFriends, this::openFindPeople);
        }
    }

    private <T> T loadPage(String pageName, String fxmlPath, Button selectedButton) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent page = loader.load();

            contentArea.getChildren().setAll(page);

            pageTitleLabel.setText(pageName);

            setActiveButton(selectedButton);

            return loader.getController();

        } catch (IOException ex) {
            ex.printStackTrace();
            toastLabel.setText("Could not load " + pageName);
            toastLabel.setVisible(true);
            return null;
        }
    }

    private void openGiftChat(int chatId, Product product) {

        MessagesController page = loadPage(
                "Messages",
                "/com/mycompany/client/fxml/Messages.fxml",
                messagesButton
        );

        if (page != null) {
            page.openGiftChat(chatId, product);
        }
    }

}
