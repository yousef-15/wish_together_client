package com.mycompany.client;

import java.io.File;
import java.net.URL;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

final class ImageFill {

    static void load(ImageView view, String path, double fitWidth, double fitHeight) {
        Rectangle clip = new Rectangle(fitWidth, fitHeight + 20);
        clip.setArcWidth(30);
        clip.setArcHeight(30);
        view.setClip(clip);

        String url = toImageUrl(path);
        if (url == null) {
            System.out.println("Image not found: " + path);
            return;
        }

        Image image = new Image(url, true);
        image.progressProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue.doubleValue() >= 1) {
                fill(view, image, fitWidth, fitHeight);
            }
        });
        if (image.getProgress() >= 1) {
            fill(view, image, fitWidth, fitHeight);
        }
    }

    private static String toImageUrl(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        if (path.startsWith("http:") || path.startsWith("https:") || path.startsWith("file:")) {
            return path;
        }

        File file = new File(path);
        if (file.exists()) {
            return file.toURI().toString();
        }

        URL resource = ImageFill.class.getResource("/com/mycompany/client/image/" + file.getName());
        return resource == null ? null : resource.toExternalForm();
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