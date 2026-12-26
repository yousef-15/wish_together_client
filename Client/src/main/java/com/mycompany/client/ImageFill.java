package com.mycompany.client;

import java.io.ByteArrayInputStream;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

final class ImageFill {

    static void load(ImageView view, String imagePath, double fitWidth, double fitHeight) {
        Rectangle clip = new Rectangle(fitWidth, fitHeight + 20);
        clip.setArcWidth(30);
        clip.setArcHeight(30);
        view.setClip(clip);

        if (imagePath == null || imagePath.isBlank()) {
            return;
        }

        String imageUrl;

        if (imagePath.startsWith("http://")
                || imagePath.startsWith("https://")
                || imagePath.startsWith("file:")) {
            imageUrl = imagePath;
        } else {
            imageUrl = new java.io.File(imagePath).toURI().toString();
        }

        fill(view, new Image(imageUrl), fitWidth, fitHeight);
    }

    static void load(ImageView view, byte[] data, double fitWidth, double fitHeight) {
        Rectangle clip = new Rectangle(fitWidth, fitHeight + 20);
        clip.setArcWidth(30);
        clip.setArcHeight(30);
        view.setClip(clip);

        if (data == null) {
            return;
        }

        fill(view, new Image(new ByteArrayInputStream(data)), fitWidth, fitHeight);
    }

    private static void fill(ImageView view, Image image, double fitWidth, double fitHeight) {
        if (image.isError()) {
            return;
        }

        double width = image.getWidth();
        double height = image.getHeight();
        double targetRatio = fitWidth / fitHeight;

        double cropWidth = Math.min(width, height * targetRatio);
        double cropHeight = Math.min(height, width / targetRatio);

        view.setImage(image);
        view.setViewport(new Rectangle2D(
                (width - cropWidth) / 2, (height - cropHeight) / 2, cropWidth, cropHeight));
        view.setPreserveRatio(false);
        view.setFitWidth(fitWidth);
        view.setFitHeight(fitHeight);
    }
}
