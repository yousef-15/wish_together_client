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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
/**
 * FXML Controller class
 *
 * @author Shahd
 */
public class RegisterController implements Initializable {


    @FXML
    private HBox rootPane;
    @FXML
    private Label errorLabel;
    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Button createButton;
    @FXML
    private Button backButtonSinIn;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML
    private void onCreateProfile(ActionEvent event) {
    }

     @FXML
    private void onBackTosin(ActionEvent event) throws IOException {
    Parent root = FXMLLoader.load(
        getClass().getResource("/com/mycompany/client/fxml/SignIn.fxml"));
    rootPane.getScene().setRoot(root);
}

}
