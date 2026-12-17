/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

 
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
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
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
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
    }

    @FXML
    private void onNof(ActionEvent event) {
    }

    @FXML
    private void OnProfile(ActionEvent event) {
    }

    @FXML
    private void OnLogout(ActionEvent event) {
    }

}
