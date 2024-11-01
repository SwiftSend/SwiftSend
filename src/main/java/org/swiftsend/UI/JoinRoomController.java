package org.swiftsend.UI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Client;

import java.io.IOException;
import java.util.Objects;

public class JoinRoomController {

    @FXML
    private TextField username;

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void goHomeHandler(MouseEvent event) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void handleJoinRoom(ActionEvent event) throws IOException {
//        Client client=new Client(username.getText());
//        client.start();
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("room-view.fxml")));
        RoomController roomController=new RoomController();
        roomController.roomInit(username.getText());
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
