package com.mycompany.client;

import ClientClasses.FriendClient;
import Session.ClientSession;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.layout.VBox;
import sharedClasses.Contribution;
import sharedClasses.Request;
import sharedClasses.Response;
import sharedClasses.UserProfile;

/**
 * FXML Controller class
 *
 * @author Shahd
 */
public class ProfileController implements Initializable {

    @FXML
    private Label avatarLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label totalGivenLabel;
    @FXML
    private VBox contributionHistoryVbox;
    @FXML
    private Button browseButton;
    @FXML
    private VBox root;

    private Runnable onOpenFriends;
    private Runnable onFindPeople;

    public void setNavigation(Runnable onOpenFriends, Runnable onFindPeople) {
        this.onOpenFriends = onOpenFriends;
        this.onFindPeople = onFindPeople;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        nameLabel.setText("Loading...");
        emailLabel.setText("");
        loadProfile();
    }

    private void loadProfile() {

        if (!ClientSession.isLoggedIn()) {
            showError("You are not signed in.");
            return;
        }

        // Network calls must not run on the JavaFX thread
        new Thread(() -> {
            try {
                Response response = ClientSession.getConnection()
                        .sendRequest(new Request("GetProfile", null));

                Platform.runLater(() -> {
                    if ("PROFILE_SUCCESS".equals(response.getStatus())) {
                        showProfile((UserProfile) response.getData());
                    } else {
                        Object detail = response.getData();
                        showError("Could not load your profile: " + response.getStatus());
                        emailLabel.setWrapText(true);
                        emailLabel.setText(detail == null ? "" : detail.toString());
                    }
                });

            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                Platform.runLater(() -> showError("Could not connect to the server."));
            }
        }).start();
    }

    private void showProfile(UserProfile profile) {
        String name = profile.getUsername();

        nameLabel.setText(name);
        emailLabel.setText(profile.getEmail());
        avatarLabel.setText(name.substring(0, Math.min(2, name.length())).toUpperCase());
        if (profile.getPicture() != null) {
            ((StackPane) avatarLabel.getParent()).getChildren()
                    .setAll(circle(profile.getPicture(), 72));
        }
        totalGivenLabel.setText("Total given " + money(profile.getTotalGiven()));

        contributionHistoryVbox.getChildren().clear();

        // The browse button is only for users who have not contributed yet
        boolean noContributions = profile.getContributions().isEmpty();
        browseButton.setVisible(noContributions);
        browseButton.setManaged(noContributions);

        if (noContributions) {
            contributionHistoryVbox.getChildren().add(new Label("No contributions yet."));
            return;
        }

        for (Contribution contribution : profile.getContributions()) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/mycompany/client/fxml/ContributionRow.fxml"));
                Node row = loader.load();
                ContributionRowController controller = loader.getController();
                controller.setContribution(contribution);
                contributionHistoryVbox.getChildren().add(row);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    static ImageView circle(byte[] data, double size) {
        ImageView view = new ImageView(new Image(new ByteArrayInputStream(data)));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setClip(new Circle(size / 2, size / 2, size / 2));
        return view;
    }

    static String money(BigDecimal value) {
        return "$" + String.format(java.util.Locale.US, "%,.2f", value);
    }

    private void showError(String message) {
        nameLabel.setText(message);
    }

    @FXML
    private void browserButton(ActionEvent event) {
        browseButton.setDisable(true);

        new Thread(() -> {
            try {
                Response response = new FriendClient(ClientSession.getConnection())
                        .getFriends();
                Platform.runLater(() -> openFriendsOrFindPeople(response));
            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                Platform.runLater(this::showFriendsError);
            }
        }).start();
    }

    private void openFriendsOrFindPeople(Response response) {
        // The user may have opened another page while we were waiting
        if (browseButton.getScene() == null) {
            return;
        }
        if (!"GET_FRIENDS_SUCCESS".equals(response.getStatus())) {
            showFriendsError();
            return;
        }
        browseButton.setDisable(false);

        if (((List<?>) response.getData()).isEmpty()) {
            onFindPeople.run();
        } else {
            onOpenFriends.run();
        }
    }

    private void showFriendsError() {
        browseButton.setDisable(false);
        contributionHistoryVbox.getChildren().setAll(
                new Label("No contributions yet."),
                new Label("Could not check your friends. Please try again."));
    }
}
