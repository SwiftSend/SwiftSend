package org.swiftsend.UI;

import java.awt.*;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class NotificationController {

    public void showSystemNotification() throws AWTException {
        if (SystemTray.isSupported()) {
            // Create a system tray icon and display it
            SystemTray tray = SystemTray.getSystemTray();
            TrayIcon trayIcon = new TrayIcon(Toolkit.getDefaultToolkit().createImage("icon.png"), "Notification");
            tray.add(trayIcon);
            trayIcon.displayMessage("New Message", "You have a new message!", TrayIcon.MessageType.INFO);
        }
    }

    public void showNotification() {
        // Show in-app notification
        showToast("You have a new message!", 3000);
    }

    public void showToast(String message, int duration) {
        // Create a new stage for the toast notification
        Stage toast = new Stage();
        toast.initStyle(StageStyle.TRANSPARENT);

        // Create a StackPane to hold the notification
        StackPane stackPane = new StackPane();
        Rectangle background = new Rectangle(300, 100);
        background.setFill(Color.rgb(0, 0, 0, 0.7)); // Semi-transparent background
        Label label = new Label(message);
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-font-size: 14px; -fx-padding: 10;");

        stackPane.getChildren().addAll(background, label);
        Scene scene = new Scene(stackPane);
        toast.setScene(scene);
        toast.setOpacity(0.8); // Set opacity
        toast.show();

        // Get the dimensions of the primary screen
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        // Position the toast in the center of the screen
        toast.setX(screenBounds.getMinX() + (screenBounds.getWidth() - 300) / 2);
        toast.setY(screenBounds.getMinY() + (screenBounds.getHeight() - 100) / 2);

        // Close the toast after the specified duration
        new Thread(() -> {
            try {
                Thread.sleep(duration);
                Platform.runLater(toast::close);
            } catch (InterruptedException e) {
                System.out.println(e.getMessage());
            }
        }).start();
    }

}
