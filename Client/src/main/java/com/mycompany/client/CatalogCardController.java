package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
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
    private Runnable onAdded;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        addButton.setOnAction(e -> addToWishlist());
    }

    public void setProduct(Product product, boolean inWishlist, Runnable onAdded) {
        this.product = product;
        this.onAdded = onAdded;
        if (inWishlist) {
            showInWishlist();
        }
        nameLabel.setText(product.getName());
        categoryLabel.setText(product.getCategoryName());
        priceLabel.setText(new DecimalFormat("$#,##0.##").format(product.getPrice()));
        ImageFill.load(productImage, product.getImagePath(), 298, 128);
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
                        case "ALREADY_EXISTS":
                            onAdded.run();
                            showInWishlist();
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

    private void showInWishlist() {
        addButton.setText("In your wishlist");
        addButton.setDisable(true);
    }
}