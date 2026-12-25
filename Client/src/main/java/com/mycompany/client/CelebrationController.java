package com.mycompany.client;

import java.net.URL;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

public class CelebrationController {

    // Put your video at src/main/resources/com/mycompany/client/video/
    private static final String VIDEO = "video/celebration.mp4";

    @FXML private VBox root;
    @FXML private Button backButton;
    @FXML private Label giftNameLabel;
    @FXML private Label friendsLabel;
    @FXML private VBox videoBox;

    private MediaPlayer player;

    public void show(String giftName, List<?> friends, Runnable onBack) {
        giftNameLabel.setText(giftName);
        friendsLabel.setText("With love from " + String.join(", ",
                friends.stream().map(String::valueOf).toArray(String[]::new)));
        backButton.setOnAction(e -> onBack.run());

        // Stop the sound when the user leaves this page
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && player != null) {
                player.dispose();
                player = null;
            }
        });
        playVideo();
    }

    private void playVideo() {
        URL url = getClass().getResource(VIDEO);
        if (url == null) {
            videoBox.getChildren().setAll(new Label("Video not found: " + VIDEO));
            return;
        }
        try {
            player = new MediaPlayer(new Media(url.toExternalForm()));
            MediaView view = new MediaView(player);
            view.setFitWidth(640);
            view.setPreserveRatio(true);

            Button replay = new Button("Play again");
            replay.getStyleClass().add("ghost");
            replay.setOnAction(e -> {
                if (player != null) {
                    player.seek(player.getStartTime());
                    player.play();
                }
            });
            player.setOnError(() -> videoBox.getChildren().setAll(
                    new Label("This video cannot be played.")));
            videoBox.getChildren().setAll(view, replay);
            player.play();
        } catch (MediaException ex) {
            ex.printStackTrace();
            videoBox.getChildren().setAll(new Label("This video cannot be played."));
        }
    }
}
