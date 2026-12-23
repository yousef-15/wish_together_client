package com.mycompany.client;


import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import sharedClasses.Product;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.WishlistItem;

public class MyWishlistItemCardController {

    @FXML
    private VBox productCard;
    @FXML
    private ImageView productImage;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Button removeButton;

    public void setItem(WishlistItem item, Runnable onRemoved) {
        Product product = item.getProduct();
        nameLabel.setText(product.getName());
        categoryLabel.setText(product.getCategoryName());
        priceLabel.setText(String.format("$%.2f", product.getPrice()));
        ImageFill.load(productImage, product.getImagePath(), 278, 140);
        showStatus(item.getStatus());
        removeButton.setOnAction(e -> remove(item.getItemId(), onRemoved));
    }

    private void showStatus(String status) {
        switch (status) {
            case "fully_funded":
                statusLabel.setText("Completed - Fully funded");
                break;
            case "purchased":
                statusLabel.setText("Completed - Purchased");
                break;
            default:
                statusLabel.setText("Available");
                statusLabel.getStyleClass().add("status-available");
                return;
        }
        statusLabel.getStyleClass().add("status-completed");
        productCard.getStyleClass().add("card-completed");
        removeButton.setVisible(false);
        removeButton.setManaged(false);
    }

    private void remove(int itemId, Runnable onRemoved) {
        removeButton.setDisable(true);
        ClientConnection connection = ClientSession.getConnection();

        new Thread(() -> {
            try {
                Request request = new Request("RemoveFromWishlist", itemId);
                Response response;

                synchronized (connection) {
                    response = connection.sendRequest(request);
                }

                Platform.runLater(() -> {
                    if ("SUCCESS".equals(response.getStatus())) {
                        onRemoved.run();
                    } else {
                        removeButton.setText("Cannot remove");
                    }
                });
            } catch (IOException | ClassNotFoundException ex) {
                Platform.runLater(() -> {
                    removeButton.setText("Failed, try again");
                    removeButton.setDisable(false);
                });
                ex.printStackTrace();
            }
        }).start();
    }
}
