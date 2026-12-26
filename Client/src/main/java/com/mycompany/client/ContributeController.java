package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import sharedClasses.Product;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.User;
import sharedClasses.WishlistItem;
import java.util.function.BiConsumer;

public class ContributeController {

    @FXML
    private VBox root;
    @FXML
    private Button backButton;
    @FXML
    private Label subtitleLabel;
    @FXML
    private ImageView giftImage;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label fundingLabel;
    @FXML
    private Label percentLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label remainingLabel;
    @FXML
    private Label limitLabel;
    @FXML
    private TextField amountField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button reviewButton;
    @FXML
    private VBox contributorList;

    private final DecimalFormat money = new DecimalFormat("$#,##0.##");
    private BigDecimal allowance = BigDecimal.ZERO;
    private int itemId;
    private String giftName = "";
    private String friendName;
    private BiConsumer<Integer, Product> onOpenChat;
    private Product giftProduct;

    public void show(User friend, int itemId, Runnable onBack, BiConsumer<Integer, Product> onOpenChat) {
        this.itemId = itemId;
        this.friendName = friend.getUsername();
        this.onOpenChat = onOpenChat;
        backButton.setOnAction(e -> onBack.run());
        subtitleLabel.setText("Give a little toward " + friendName + "'s wish.");

        amountField.textProperty().addListener((obs, oldText, newText) -> validate());
        amountField.setOnAction(e -> review()); // Enter key
        reviewButton.setOnAction(e -> review());
        load("");
    }

    private void load(String feedback) {
        root.setDisable(true);
        reviewButton.setDisable(true);
        ClientConnection connection = ClientSession.getConnection();
        connection.sendRequest("GetFriendGift", itemId)
                .thenAccept(response -> Platform.runLater(()
                        -> display(response, feedback)
                ))
                .exceptionally(ex -> {
                    connectionError((Exception) ex);
                    return null;
                });
    }

    @SuppressWarnings("unchecked")
    private void display(Response response, String feedback) {
        if (!"SUCCESS".equals(response.getStatus())) {
            // Stay disabled except for the back button
            root.setDisable(false);
            amountField.getParent().setDisable(true);
            errorLabel.setText("Could not load this gift (" + response.getStatus() + ").");
            return;
        }
        root.setDisable(false);
        HashMap<String, Object> data = (HashMap<String, Object>) response.getData();
        WishlistItem item = (WishlistItem) data.get("item");
        Product product = item.getProduct();
        giftProduct = product;
        BigDecimal price = BigDecimal.valueOf(product.getPrice());
        BigDecimal collected = BigDecimal.valueOf(item.getTargetPrice());
        BigDecimal remaining = price.subtract(collected).max(BigDecimal.ZERO);
        if ("purchased".equals(item.getStatus())) {
            remaining = BigDecimal.ZERO;
        }
        // The server applies the 25% limit and checks it again on contribute
        allowance = (BigDecimal) data.get("allowance");
        if (remaining.signum() == 0) {
            limitLabel.setText("This gift is complete.");
        } else if (allowance.signum() == 0) {
            limitLabel.setText("You have reached your 25% limit for this gift.");
        } else {
            limitLabel.setText("You can give up to " + money.format(allowance)
                    + " (25% limit per friend). No real payment is collected.");
        }
        double progress = price.signum() > 0
                ? Math.min(item.getTargetPrice() / product.getPrice(), 1) : 0;

        giftName = product.getName();
        categoryLabel.setText(product.getCategoryName());
        nameLabel.setText(giftName);
        fundingLabel.setText(money.format(collected) + " of " + money.format(price));
        percentLabel.setText((progress >= 1 ? 100 : Math.min(99, Math.round(progress * 100))) + "%");
        progressBar.setProgress(progress);
        remainingLabel.setText(remaining.signum() == 0
                ? "Fully funded" : money.format(remaining) + " to go");

        amountField.setDisable(allowance.signum() == 0);
        amountField.clear();
        validate();
        errorLabel.setText(feedback);
        showContributors((ArrayList<HashMap<String, Object>>) data.get("contributors"));

        // Loaded last, so a bad image path cannot hide the price or contributors
        try {
            ImageFill.load(giftImage, product.getImagePath(), 426, 250);
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }
    }

    private void showContributors(ArrayList<HashMap<String, Object>> contributors) {
        contributorList.getChildren().clear();
        if (contributors.isEmpty()) {
            contributorList.getChildren().add(new Label("Be the first to contribute."));
        }
        for (HashMap<String, Object> row : contributors) {
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("fxml/ContributorRow.fxml"));
                Parent node = loader.load();
                ContributorRowController controller = loader.getController();
                controller.setContributor((String) row.get("username"),
                        (BigDecimal) row.get("amount"), (byte[]) row.get("picture"));
                contributorList.getChildren().add(node);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * The typed amount, or null when it is not a valid contribution.
     */
    private BigDecimal amount() {
        String text = amountField.getText().trim();
        if (!text.matches("\\d{1,9}(\\.\\d{1,2})?")) {
            return null;
        }
        BigDecimal value = new BigDecimal(text);
        return value.signum() > 0 && value.compareTo(allowance) <= 0 ? value : null;
    }

    private void validate() {
        BigDecimal value = amount();
        reviewButton.setDisable(value == null);
        errorLabel.setText(value != null || amountField.getText().trim().isEmpty() ? ""
                : "Enter an amount up to " + money.format(allowance) + ".");
    }

    private void review() {
        BigDecimal value = amount();
        if (value == null) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Give " + money.format(value) + " toward " + friendName + "'s "
                + giftName + "?\nNo real payment is collected.",
                ButtonType.CANCEL, ButtonType.OK);
        alert.setTitle("Review contribution");
        alert.setHeaderText(null);
        alert.initOwner(root.getScene().getWindow());
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            send(value);
        }
    }

    private void send(BigDecimal value) {
        root.setDisable(true);
        HashMap<String, Object> data = new HashMap<>();
        data.put("itemId", itemId);
        data.put("amount", value);
        ClientConnection connection = ClientSession.getConnection();
        connection.sendRequest("Contribute", data)
                .thenAccept(response -> Platform.runLater(() -> {

                    if ("SUCCESS".equals(response.getStatus())) {

                        if (response.getData() instanceof Integer) {

                            int chatId = (Integer) response.getData();

                            onOpenChat.accept(chatId, giftProduct);

                        } else {
                            root.setDisable(false);
                            errorLabel.setText(
                                    "Contribution succeeded, but the chat ID was not returned."
                            );
                        }

                    } else {
                        load(feedback(response.getStatus()));
                    }

                }))
                .exceptionally(ex -> {
                    connectionError((Exception) ex);
                    return null;
                });
    }

    private String feedback(String status) {
        switch (status) {
            case "SUCCESS":
                return "Thank you! Your contribution was added.";
            case "AMOUNT_TOO_HIGH":
                return "The amount is now over what you can give. Choose a smaller one.";
            default:
                return "Could not add your contribution.";
        }
    }

    private void connectionError(Exception ex) {
        ex.printStackTrace();
        Platform.runLater(() -> {
            root.setDisable(false);
            errorLabel.setText("Connection error. Reopen this page to check the latest total.");
        });
    }
}
