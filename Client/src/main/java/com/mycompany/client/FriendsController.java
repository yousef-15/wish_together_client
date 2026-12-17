/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author HP
 */
public class FriendsController implements Initializable {


    @FXML
    private VBox root;
    @FXML
    private TabPane friendTabs;
    @FXML
    private Tab myFriendsTab;
    @FXML
    private TextField friendSearchField;
    @FXML
    private VBox friendsList;
    @FXML
    private Tab requestsTab;
    @FXML
    private VBox receivedList;
    @FXML
    private VBox sentList;
    @FXML
    private Tab findPeopleTab;
    @FXML
    private TextField peopleSearchField;
    @FXML
    private Label peopleCountLabel;
    @FXML
    private VBox peopleList;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
