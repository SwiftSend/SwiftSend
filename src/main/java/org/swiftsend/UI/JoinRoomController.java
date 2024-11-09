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
import java.net.InetAddress;
import java.util.Objects;

public class JoinRoomController {

    @FXML
    private TextField username;

    private Stage stage;
    private Scene scene;
    private Parent root;
    private Stage primaryStage;

    public void joinRoomInit(Stage stage){
        this.primaryStage=stage;
        System.out.println(this.primaryStage);
    }


    public void goHomeHandler(MouseEvent event) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }




    public void handleJoinRoom(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("radar-view.fxml"));
        root = loader.load();
        String myIPAddress = InetAddress.getLocalHost().getHostAddress();
        String[] ipSegments = myIPAddress.split("\\."); // Split IP by '.'
        String lastTwoSegments = ipSegments[2] + ipSegments[3];

        String fullUsername = username.getText() + ": " + lastTwoSegments;
        Client client = new Client(fullUsername,this.primaryStage);
        client.listenForServerBroadcast();

        RadarController radarController= loader.getController();
        radarController.radarInit(event,fullUsername,client);

        // Get the controller instance associated with room-view.fxml
//        RoomController roomController = loader.getController();
//        roomController.roomInit(username.getText(),client);

        stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

}
