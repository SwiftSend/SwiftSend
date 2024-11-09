package org.swiftsend.UI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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

    @FXML private Button show;

    private Stage stage;
    private Scene scene;
    private Parent root;
    private Stage primaryStage;

    public void createRoomInit(Stage stage){
        this.primaryStage=stage;
        System.out.println(this.primaryStage);
    }

    public void goHomeHandler(MouseEvent event) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));
        this.stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void handleCreateRoom(ActionEvent event) throws IOException {
        String myIPAddress = InetAddress.getLocalHost().getHostAddress();
        String[] ipSegments = myIPAddress.split("\\.");
        String lastTwoSegments = ipSegments[2] + ipSegments[3];

        String fullUsername = username.getText() + ": " + lastTwoSegments;

        Server server = new Server(fullUsername);
        System.out.println("Server created");
        server.start();


        // Start the client after the server is running
        Client client = new Client(fullUsername,primaryStage);
        //client.listenForServerBroadcast();


        client.connectToServer(myIPAddress,5000);


        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("room-view.fxml"));
        root = loader.load();
        //Get the controller instance associated with room-view.fxml
        RoomController roomController = loader.getController();
        roomController.roomInit(fullUsername, client, server);  // Pass the client instance

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }


}
