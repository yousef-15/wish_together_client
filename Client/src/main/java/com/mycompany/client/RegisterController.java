
package com.mycompany.client;

import sharedClasses.User;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.RegisterRequest;
import ClientClasses.ClientConnection;

import java.net.URL;
import java.util.ResourceBundle;
import java.io.IOException;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        errorLabel.setText("");
    }

    @FXML
    private void onCreateProfile(ActionEvent event) {

        String username = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        
        if (username.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {

            errorLabel.setText("Please fill in all fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        createButton.setDisable(true);
        errorLabel.setText("Creating your account...");

        
        new Thread(() -> {

            try (ClientConnection connection =
                    new ClientConnection("10.145.0.236", 5005)) {

                connection.connect();

                User user = new User(username, email, password);

                RegisterRequest registerRequest =
                        new RegisterRequest(user);

                Request request =
                        new Request("Register", registerRequest);

                Response response =
                        connection.sendRequest(request);

                Platform.runLater(() -> {

                    createButton.setDisable(false);

                    switch (response.getStatus()) {

                        case "REGISTER_SUCCESS":
                            errorLabel.setText("Account created successfully!");
                            break;

                        case "USERNAME_EXISTS":
                            errorLabel.setText("Username already exists.");
                            break;

                        case "EMAIL_EXISTS":
                            errorLabel.setText("Email already exists.");
                            break;

                        case "USER_ALREADY_EXISTS":
                            errorLabel.setText("Username or email already exists.");
                            break;

                        default:
                            errorLabel.setText("Registration failed.");
                            break;
                    }
                });

            } catch (IOException | ClassNotFoundException ex) {

                Platform.runLater(() -> {
                    createButton.setDisable(false);
                    errorLabel.setText("Could not connect to the server.");
                });

                ex.printStackTrace();
            }

        }).start();
    }

    @FXML
    private void onBackTosin(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(
            getClass().getResource(
                "/com/mycompany/client/fxml/SignIn.fxml"
            )
        );

        rootPane.getScene().setRoot(root);
    }
}
