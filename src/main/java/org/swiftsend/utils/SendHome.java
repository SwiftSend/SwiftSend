package org.swiftsend.utils;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.swiftsend.MainApplication;

import java.io.IOException;
import java.util.Objects;

public class SendHome {

    private String message;
    private Stage primaryStage;
    public SendHome(String message, Stage primaryStage){
        this.message=message;
        this.primaryStage=primaryStage;
    }


    public void sendHomeInitiator() {
//         Create and show the progress bar window
        Platform.runLater(() -> {
            Stage sendHomeDialogueStage=new Stage();
            sendHomeDialogueStage.initStyle(StageStyle.UTILITY);
            Label msg=new Label(message);
            Button homeBtn=new Button("Go Home");

            // Define button actions
            homeBtn.setOnAction(event -> {
                goHomeController(event); // go to home page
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


    void goHomeController(Event event) {
        Platform.runLater(() -> {
            try {
                // Load the new FXML file for the home screen
                Parent homeRoot = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));

                // Set the new scene or update the current scene's root
                primaryStage = (Stage)((Node)event.getSource()).getScene().getWindow();
                Scene scene = new Scene(homeRoot);
                primaryStage.setScene(scene);
                primaryStage.show(); // Ensure the stage is displayed with the new scene
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

    }

}
