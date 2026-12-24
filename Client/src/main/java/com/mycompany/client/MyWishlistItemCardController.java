package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.text.DecimalFormat;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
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
    private VBox fundingBox;
    @FXML
    private ProgressBar fundingBar;
    @FXML
    private Label targetPriceLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Button removeButton;

    public void setItem(WishlistItem item, Runnable onRemoved) {
        Product product = item.getProduct();
        nameLabel.setText(product.getName());
        categoryLabel.setText(product.getCategoryName());
        DecimalFormat money = new DecimalFormat("$#,##0.##");
        priceLabel.setText(money.format(product.getPrice()));
        ImageFill.load(productImage, product.getImagePath(), 298, 128);

        double collected = item.getTargetPrice();
        double progress = product.getPrice() > 0
                ? Math.min(collected / product.getPrice(), 1) : 0;

        if (collected > 0) {
            fundingBar.setProgress(progress);
            targetPriceLabel.setText(money.format(collected) + " of "
                    + money.format(product.getPrice())
                    + " (" + (int) (progress * 100) + "%)");
            show(fundingBox, true);
            removeButton.setDisable(true);
        }

        boolean completed = "fully_funded".equals(item.getStatus())
                || "purchased".equals(item.getStatus())
                || progress >= 1;
        if (completed) {
            showCompleted();
        }

        removeButton.setOnAction(e -> remove(item.getItemId(), onRemoved));
    }

    private void showCompleted() {
        statusLabel.setText("Completed");
        show(statusLabel, true);
        productCard.getStyleClass().add("card-completed");
        removeButton.setVisible(false);
        removeButton.setManaged(false);
    }

    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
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