package org.swiftsend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) {
        try {

            // FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
            Parent root=FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));
            Scene scene = new Scene(root);
            stage.setTitle("SwiftSend");
            // stage.setResizable(false);
            stage.setScene(scene);
            stage.show();
        }catch(Throwable e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}