/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;


import ClientClasses.ClientConnection;
import Navigate.NavigateHelper;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import sharedClasses.LoginRequest;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.User;

public class SignInController implements Initializable {


    @FXML
    private HBox rootPane;
    @FXML
    private Label errorLabel;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button signInButton;
    @FXML
    private Button registerButton;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        errorLabel.setText("");
    }    
    
    @FXML
    private void onSinIn(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter your email and password.");
            return;
        }
        signInButton.setDisable(true);
        errorLabel.setText("Signing in...");
        
        new Thread(() -> {
            try (ClientConnection connection =
                    new ClientConnection("localhost", 5005)) {

                connection.connect();

                // Create User containing email and password
                User user = new User(null, email, password);

                // Create LoginRequest
                LoginRequest loginRequest = new LoginRequest(user);

                // Create Request
                Request request = new Request("Login", loginRequest);

                // Send request and receive response
                Response response = connection.sendRequest(request);

                Platform.runLater(() -> {

                    signInButton.setDisable(false);

                    switch (response.getStatus()) {

                        case "LOGIN_SUCCESS":

                            User loggedInUser = (User) response.getData();

                            errorLabel.setText("Welcome, " +
                                    loggedInUser.getUsername());
                            
                            // go to mainLayout page that has Home with the data for that user 
                            NavigateHelper.navigate(rootPane, "/com/mycompany/client/fxml/MainLayout.fxml");

                            break;

                        case "INVALID_CREDENTIALS":
                            errorLabel.setText("Incorrect email or password.");
                            break;

                        default:
                            errorLabel.setText("Login failed.");
                            break;
                    }
                });

            } catch (IOException | ClassNotFoundException ex) {

                Platform.runLater(() -> {
                    signInButton.setDisable(false);
                    errorLabel.setText("Could not connect to the server.");
                });

                ex.printStackTrace();
            }

        }).start();
    }

     @FXML
   private void onregisterButton(ActionEvent event) throws IOException {
    Parent root = FXMLLoader.load(
        getClass().getResource("/com/mycompany/client/fxml/Register.fxml"));
        rootPane.getScene().setRoot(root);
    }
}
