package com.mycompany.client;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class ContributorRowController {

    @FXML private ImageView avatarImage;
    @FXML private Label nameLabel;
    @FXML private Label amountLabel;

    public void setContributor(String username, BigDecimal amount, byte[] picture) {
        nameLabel.setText(username);
        amountLabel.setText(new DecimalFormat("$#,##0.##").format(amount));
        Avatar.show(avatarImage, picture, username);
    }
}
