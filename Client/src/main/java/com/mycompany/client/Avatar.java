package com.mycompany.client;

import java.io.ByteArrayInputStream;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.SnapshotParameters;
import javafx.geometry.VPos;
import javafx.scene.text.TextAlignment;

/** Shows a user's picture, or their initials when they have none. */
final class Avatar {

    static void show(ImageView view, byte[] picture, String username) {
        double size = view.getFitWidth();
        view.setClip(new Circle(size / 2, size / 2, size / 2));
        if (picture != null) {
            view.setImage(new Image(new ByteArrayInputStream(picture)));
            return;
        }
        Canvas canvas = new Canvas(size, size);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#eee7fe"));
        g.fillOval(0, 0, size, size);
        g.setFill(Color.web("#5431ad"));
        g.setFont(Font.font("System", FontWeight.BOLD, size * 0.34));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(username.substring(0, Math.min(2, username.length())).toUpperCase(),
                size / 2, size / 2);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        view.setImage(canvas.snapshot(params, null));
    }
}
