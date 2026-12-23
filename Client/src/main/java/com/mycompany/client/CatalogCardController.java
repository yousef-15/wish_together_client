package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import sharedClasses.Product;
import sharedClasses.Request;
import sharedClasses.Response;

public class CatalogCardController implements Initializable {

    @FXML
    private ImageView productImage;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private Button addButton;

    private Product product;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        addButton.setOnAction(e -> addToWishlist());
    }

    public void setProduct(Product product) {
        this.product = product;
        nameLabel.setText(product.getName());
        categoryLabel.setText(product.getCategoryName());
        priceLabel.setText(String.format("$%.2f", product.getPrice()));
        ImageFill.load(productImage, product.getImagePath(), 268, 125);
    }

    private void addToWishlist() {
        addButton.setDisable(true);
        ClientConnection connection = ClientSession.getConnection();

        new Thread(() -> {
            try {
                Request request = new Request("AddToWishlist", product.getId());
                Response response;

                synchronized (connection) {
                    response = connection.sendRequest(request);
                }

                Platform.runLater(() -> {
                    switch (response.getStatus()) {
                        case "SUCCESS":
                            addButton.setText("Added");
                            break;
                        case "ALREADY_EXISTS":
                            addButton.setText("In wishlist");
                            break;
                        default:
                            addButton.setText("Failed, try again");
                            addButton.setDisable(false);
                            break;
                    }
                });
            } catch (IOException | ClassNotFoundException ex) {
                Platform.runLater(() -> {
                    addButton.setText("Failed, try again");
                    addButton.setDisable(false);
                });
                ex.printStackTrace();
            }
        }).start();
    }
}
