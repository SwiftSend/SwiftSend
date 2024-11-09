package org.swiftsend.UI;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.swiftsend.MainApplication;

import java.io.IOException;
import java.util.Objects;

public class MainController {

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void handleCreateRoom(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("create-room-view.fxml"));
        root = loader.load();
        //Get the controller instance associated with room-view.fxml
        CreateRoomController createRoomController = loader.getController();

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        createRoomController.createRoomInit(stage);
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void handleJoinRoom(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("join-room-view.fxml"));
        root = loader.load();
        //Get the controller instance associated with room-view.fxml
        JoinRoomController joinRoomController = loader.getController();

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        joinRoomController.joinRoomInit(stage);
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

}