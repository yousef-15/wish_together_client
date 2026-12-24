/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

import Navigate.NavigateHelper;
import Session.ClientSession;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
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
import sharedClasses.User;

/**
 * FXML Controller class
 *
 * @author Shahd
 */
public class MainLayoutController implements Initializable {

    @FXML
    private StackPane rootPane;
    @FXML
    private Button homeButton;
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

        ClientSession.logout();

        NavigateHelper.navigate(
                rootPane,
                "/com/mycompany/client/fxml/SignIn.fxml"
        );
    }

    private void setActiveButton(Button selectedButton) {

        Button[] buttons = {
            homeButton,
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

        selectedButton.getStyleClass().remove("nav");
        selectedButton.getStyleClass().add("nav-active");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User currentUser = ClientSession.getCurrentUser();

        if (currentUser != null) {

            accountMenu.setText(currentUser.getUsername());
            
            String imagePath = currentUser.getProfilePicture();

            if (imagePath == null || imagePath.isBlank()) {

                setAvatarInitials(currentUser.getUsername());

                headerAvatar.setVisible(false);
                avatarInitials.setVisible(true);

            } else {

                Image image = new Image(imagePath, true);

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

        }
    }

    @FXML
    private void OnHome(ActionEvent event) {
    }

    @FXML
    private void OnProduct(ActionEvent event) {
    }

    @FXML
    private void Onwishlist(ActionEvent event) {
    }

    @FXML
    private void onFriend(ActionEvent event) {
    }

    @FXML
    private void Onmessage(ActionEvent event) {
        loadPage(
                "Messages",
                "/com/mycompany/client/fxml/Messages.fxml",
                messagesButton
        );
    }

    @FXML
    private void onNof(ActionEvent event) {
    }

    @FXML
    private void OnProfile(ActionEvent event) {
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

    }

    private void loadPage(String pageName, String fxmlPath, Button selectedButton) {

        try {
            Parent page = FXMLLoader.load(
                    getClass().getResource(fxmlPath)
            );

            contentArea.getChildren().setAll(page);

            pageTitleLabel.setText(pageName);

            setActiveButton(selectedButton);

        } catch (IOException ex) {
            ex.printStackTrace();
            toastLabel.setText("Could not load " + pageName);
            toastLabel.setVisible(true);
        }
    }

}
