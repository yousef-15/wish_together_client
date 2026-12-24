package com.mycompany.client;

import ClientClasses.ClientConnection;
import Session.ClientSession;
import java.io.IOException;
import java.net.URL;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.Vector;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import sharedClasses.Product;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.WishlistItem;

public class ProductsController implements Initializable {

    @FXML
    private VBox root;
    @FXML
    private Button myWishlistButton;
    @FXML
    private Label countLabel;
    @FXML
    private TextField searchField;
    @FXML
    private FlowPane catalogPane;

    private Vector<Product> products = new Vector<>();
    private final Set<Integer> wishlistIds = new HashSet<>();
    private Runnable onOpenWishlist;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        searchField.textProperty().addListener((obs, oldText, newText) -> showProducts());
        myWishlistButton.setOnAction(e -> onOpenWishlist.run());
        load();
    }

    public void setOnOpenWishlist(Runnable onOpenWishlist) {
        this.onOpenWishlist = onOpenWishlist;
    }

    private void load() {
        countLabel.setText("Loading...");

        ClientConnection connection = ClientSession.getConnection();

        new Thread(() -> {

            try {

                Response response;
                Response wishlist;

                synchronized (connection) {
                    response = connection.sendRequest(new Request("GetProducts", null));
                    wishlist = connection.sendRequest(new Request("GetWishlist", null));
                }

                Platform.runLater(() -> {

                    if ("SUCCESS".equals(wishlist.getStatus())) {
                        for (WishlistItem item : (Vector<WishlistItem>) wishlist.getData()) {
                            wishlistIds.add(item.getProduct().getId());
                        }
                    }

                    if ("SUCCESS".equals(response.getStatus())) {
                        products = (Vector<Product>) response.getData();
                        showProducts();
                    } else {
                        countLabel.setText("Could not load products.");
                    }
                });

            } catch (IOException | ClassNotFoundException ex) {

                Platform.runLater(() ->
                        countLabel.setText("Could not connect to the server."));

                ex.printStackTrace();
            }

        }).start();
    }

    private void showProducts() {
        String search = searchField.getText().trim().toLowerCase();
        catalogPane.getChildren().clear();

        for (Product product : products) {
            if (!product.getName().toLowerCase().contains(search)) {
                continue;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/mycompany/client/fxml/CatalogCard.fxml"));
                Parent card = loader.load();
                CatalogCardController controller = loader.getController();
                controller.setProduct(product, wishlistIds.contains(product.getId()),
                        () -> wishlistIds.add(product.getId()));
                catalogPane.getChildren().add(card);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        countLabel.setText(catalogPane.getChildren().size() + " products");
    }
}