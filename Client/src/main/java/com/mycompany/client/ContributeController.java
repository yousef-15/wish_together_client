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
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author HP
 */
public class ContributeController implements Initializable {


    @FXML
    private VBox root;
    @FXML
    private Button backButton;
    @FXML
    private ImageView giftImage;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label fundingLabel;
    @FXML
    private Label percentLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label remainingLabel;
    @FXML
    private Label balanceLabel;
    @FXML
    private ToggleButton amount5Button;
    @FXML
    private ToggleButton amount10Button;
    @FXML
    private ToggleButton amount25Button;
    @FXML
    private ToggleButton amount50Button;
    @FXML
    private TextField amountField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button reviewButton;
    @FXML
    private Button secretChatButton;
    @FXML
    private VBox contributorList;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
