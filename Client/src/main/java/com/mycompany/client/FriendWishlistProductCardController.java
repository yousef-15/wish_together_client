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
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
/**
 * FXML Controller class
 *
 * @author HP
 */
public class FriendWishlistProductCardController implements Initializable {


    @FXML
    private ImageView productImage;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label productNameLabel;
    @FXML
    private Label contributionLabel;
    @FXML
    private Label percentageLabel;
    @FXML
    private ProgressBar contributionProgress;
    @FXML
    private Button contributeButton;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
