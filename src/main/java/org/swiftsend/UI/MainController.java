package org.swiftsend.UI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Client;

import java.io.IOException;
import java.util.Objects;

public class MainController {


    @FXML
    private TextField username;


    private Client client;

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void handleCreateRoom(ActionEvent event) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("create-room-view.fxml")));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void join(ActionEvent e) throws IOException {
        client = new Client(username.getText());
        client.listenForFile();
        client.sendFile();
    }

}
