package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.Vector;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.WishlistItem;

public class MyWishlistController implements Initializable {

    @FXML
    private VBox root;
    @FXML
    private Button browseButton;
    @FXML
    private Label emptyLabel;
    @FXML
    private FlowPane wishlistPane;

    private Runnable onBrowse;
    private int highlightedItemId;

    /** Shows this wish first with a coloured border. */
    public void highlight(int itemId) {
        highlightedItemId = itemId;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        browseButton.setOnAction(e -> onBrowse.run());
        loadWishlist();
    }

    public void setOnBrowse(Runnable onBrowse) {
        this.onBrowse = onBrowse;
    }

    private void loadWishlist() {
        showMessage("Loading...");
        ClientConnection connection = ClientSession.getConnection();

        new Thread(() -> {
            try {
                Response response;

                synchronized (connection) {
                    response = connection.sendRequest(new Request("GetWishlist", null));
                }

                Platform.runLater(() -> {
                    if ("SUCCESS".equals(response.getStatus())) {
                        showItems((Vector<WishlistItem>) response.getData());
                    } else {
                        showMessage("Could not load your wishlist.");
                    }
                });
            } catch (IOException | ClassNotFoundException ex) {
                Platform.runLater(() ->
                        showMessage("Could not connect to the server."));
                ex.printStackTrace();
            }
        }).start();
    }

    private void showItems(Vector<WishlistItem> items) {
        wishlistPane.getChildren().clear();

        for (WishlistItem item : items) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/mycompany/client/fxml/myWishlistItemCard.fxml"));
                Parent card = loader.load();
                MyWishlistItemCardController controller = loader.getController();
                controller.setItem(item, this::loadWishlist);
                if (item.getItemId() == highlightedItemId) {
                    // A glow does not change the card's inner size, unlike a thicker border
                    card.setStyle("-fx-border-color: #6944c8; "
                            + "-fx-effect: dropshadow(gaussian, #6944c8, 14, 0.35, 0, 0);");
                    wishlistPane.getChildren().add(0, card);
                } else {
                    wishlistPane.getChildren().add(card);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        showMessage(items.isEmpty() ? "No wishes here yet." : null);
    }

    private void showMessage(String message) {
        emptyLabel.setText(message);
        emptyLabel.setVisible(message != null);
        emptyLabel.setManaged(message != null);
    }
}
