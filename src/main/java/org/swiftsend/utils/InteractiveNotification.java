package org.swiftsend.utils;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class InteractiveNotification {

    private String message;
    public InteractiveNotification(String message){
        this.message=message;
    }


    public void display() {
//         Create and show the progress bar window
        Platform.runLater(() -> {
            Stage sendHomeDialogueStage=new Stage();
            sendHomeDialogueStage.initStyle(StageStyle.UTILITY);
            Label msg=new Label(message);
            Button homeBtn=new Button("OK");

            // Define button actions
            homeBtn.setOnAction(event -> {
                sendHomeDialogueStage.close();  // Close the window
            });



            StackPane root = new StackPane(); // 10px spacing between buttons


            // VBox for vertical layout (Label on top, buttons below)
            VBox vbox = new VBox(20, msg, homeBtn);
            vbox.setStyle("-fx-alignment: center;");
            root.getChildren().add(vbox);
            Scene scene = new Scene(root, 450, 100);
            sendHomeDialogueStage.setScene(scene);
            sendHomeDialogueStage.show();
        });
    }



}
