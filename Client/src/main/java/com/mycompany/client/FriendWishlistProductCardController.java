package com.mycompany.client;

import java.text.DecimalFormat;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import sharedClasses.Product;
import sharedClasses.WishlistItem;

public class FriendWishlistProductCardController {

    @FXML private ImageView productImage;
    @FXML private Label categoryLabel;
    @FXML private Label productNameLabel;
    @FXML private Label contributionLabel;
    @FXML private Label percentageLabel;
    @FXML private ProgressBar contributionProgress;
    @FXML private Button contributeButton;

    public void setItem(WishlistItem item, String friendName, Runnable onContribute) {
        Product product = item.getProduct();
        double collected = item.getTargetPrice();
        double progress = product.getPrice() > 0
                ? Math.min(collected / product.getPrice(), 1) : 0;
        DecimalFormat money = new DecimalFormat("$#,##0.##");

        ImageFill.load(productImage, product.getImagePath(), 254, 145);
        categoryLabel.setText(friendName + "'s wishlist");
        productNameLabel.setText(product.getName());
        contributionLabel.setText(money.format(collected) + " of "
                + money.format(product.getPrice()));
        percentageLabel.setText((progress >= 1 ? 100 : Math.min(99, Math.round(progress * 100))) + "%");
        contributionProgress.setProgress(progress);

        if (progress >= 1 || "purchased".equals(item.getStatus())) {
            contributeButton.setText("Completed");
            contributeButton.setDisable(true);
        }
        contributeButton.setOnAction(e -> onContribute.run());
    }
}
