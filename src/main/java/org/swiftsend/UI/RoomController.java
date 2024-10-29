package org.swiftsend.UI;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Server;

import java.io.IOException;
import java.util.Objects;

public class RoomController {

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

    public void create(ActionEvent event) throws IOException {
        Server server=new Server();
        System.out.println("Server created");
        server.start();
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("connected-uesrs-view.fxml")));
        stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
