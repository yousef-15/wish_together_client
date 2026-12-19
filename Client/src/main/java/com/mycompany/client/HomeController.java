/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author HP
 */
public class HomeController implements Initializable {


    @FXML
    private VBox root;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Button browseButton;
    @FXML
    private Label friendCountLabel;
    @FXML
    private Button openFriendsButton;
    @FXML
    private Label wishCountLabel;
    @FXML
    private Button openWishlistButton;
    @FXML
    private Label balanceLabel;
    @FXML
    private Button openBalanceButton;
    @FXML
    private Button viewWishlistButton;
    @FXML
    private FlowPane myWishlistPane;
    @FXML
    private Button exploreButton;
    @FXML
    private FlowPane friendWishlistPane;
    @FXML
    private Button seeFriendsButton;
    @FXML
    private HBox friendsStrip;
    @FXML
    private Button viewActivityButton;
    @FXML
    private VBox activityList;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
