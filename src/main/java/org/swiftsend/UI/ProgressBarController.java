package org.swiftsend.UI;

import javafx.fxml.FXML;
import javafx.scene.control.ProgressBar;
import javafx.event.ActionEvent;

public class ProgressBarController {

    @FXML
    private ProgressBar progressBar;

    // Set progress method
    public void setProgress(double value) {
        if (value >= 0 && value <= 1) {
            progressBar.setProgress(value);
        }
    }

    // Increment progress method
    public void incrementProgress(double increment) {
        double newProgress = progressBar.getProgress() + increment;
        progressBar.setProgress(Math.min(newProgress, 1.0)); // Cap progress at 1.0
    }

    // Reset progress method
    public void resetProgress() {
        progressBar.setProgress(0.0);
    }

    // Handle cancel action
    @FXML
    private void handleCancel(ActionEvent event) {
        // Add functionality to handle cancel, such as stopping tasks
        System.out.println("Progress canceled.");
        resetProgress();
    }
}
