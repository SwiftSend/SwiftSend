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
import org.swiftsend.socket.Server;

import java.io.IOException;
import java.net.InetAddress;
import java.util.Objects;

public class CreateRoomController {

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

    public void handleCreateRoom(ActionEvent event) throws IOException {
        // Start the server first
        Server server = new Server(username.getText());
        System.out.println("Server created");
        server.start();

        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("room-view.fxml"));
        root = loader.load();
        // Start the client after the server is running
        Client client = new Client(username.getText(),stage);
        //client.listenForServerBroadcast();
        String myIPAddress = InetAddress.getLocalHost().getHostAddress();
        
        client.connectToServer(myIPAddress,5000);


        //Get the controller instance associated with room-view.fxml
        RoomController roomController = loader.getController();
        roomController.roomInit(username.getText(), client, server);  // Pass the client instance

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }


}
