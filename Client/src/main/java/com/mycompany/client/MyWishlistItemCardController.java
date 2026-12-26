package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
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
        ImageFill.load(productImage, product.getImagePath(), 296, 128);

        double collected = item.getTargetPrice();
        double progress = product.getPrice() > 0
                ? Math.min(collected / product.getPrice(), 1) : 0;

        // The owner always sees how far the gift has got, starting at 0%
        fundingBar.setProgress(progress);
        targetPriceLabel.setText(money.format(collected) + " of "
                + money.format(product.getPrice()) + " ("
                + (progress >= 1 ? 100 : Math.min(99, Math.round(progress * 100))) + "%)");
        show(fundingBox, true);
        removeButton.setDisable(collected > 0);

        boolean completed = "fully_funded".equals(item.getStatus())
                || "purchased".equals(item.getStatus())
                || progress >= 1;
        if (completed) {
            showCompleted();
        }

        removeButton.setOnAction(e -> {
            System.out.println("DELETE BUTTON CLICKED");
            System.out.println("Item ID: " + item.getItemId());
            remove(item.getItemId(), onRemoved);
        });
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

        connection.sendRequest("RemoveFromWishlist", itemId)
                .thenAccept(response -> Platform.runLater(() -> {
                    if ("SUCCESS".equals(response.getStatus())) {
                        System.out.println("Item removed successfully");
                        onRemoved.run();
                    } else {
                        System.out.println("Removal failed: " + response.getStatus());
                        removeButton.setText("Cannot remove");
                        removeButton.setDisable(false);
                    }
                }))
                .exceptionally(ex -> {
                    ex.printStackTrace();

                    Platform.runLater(() -> {
                        removeButton.setText("Failed, try again");
                        removeButton.setDisable(false);
                    });

                    return null;
                });
    }
}
