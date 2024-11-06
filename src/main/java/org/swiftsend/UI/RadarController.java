package org.swiftsend.UI;

import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class RadarController {

    @FXML
    private Pane radarPane; // Reference to the Pane element

    @FXML
    private Circle circle1, circle2, circle3, circle4;

    private Client client;
    private String username;
    private HashSet<String> s=new HashSet<>();

    // Observable list to hold and refresh the labels
    private ObservableList<Label> labelList = FXCollections.observableArrayList();

    public void initialize() {
        // Initialize the radar circles' animation
        animateCircle(circle1, 1.0);
        animateCircle(circle2, 1.5);
        animateCircle(circle3, 2.0);
        animateCircle(circle4, 2.5);

        // Add labels dynamically
//        addLabels();

        // Bind labels to the radarPane
        radarPane.getChildren().addAll(labelList);
    }

    private void getServers(){
        s=client.getAvailableServers();
    }
    public void radarInit(ActionEvent event, String username, Client client){
        this.client=client;
        this.username=username;
        getServers();
        addLabels(event);
    }

    // Method to add labels dynamically to the radar pane
    private void addLabels(ActionEvent event) {
        // Create label objects and position them around the radar
        for(String str:s){
            Label box1 = createLabel(event, str, 370, 200);
            labelList.add(box1);
        }
    }

    // Helper method to create and return a clickable label
    private Label createLabel(ActionEvent event, String text, double x, double y) {
        Label label = new Label(text);
        label.setLayoutX(x);
        label.setLayoutY(y);
        label.setStyle("-fx-border-color: black; -fx-padding: 5; -fx-background-color: white;");

        // Set click event for label
        label.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent e) {
                try {
                    onLabelClick(event,label);  // Handle the click on this label
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        return label;
    }

    // Event handler when a label is clicked
    private void onLabelClick(ActionEvent event,Label label) throws IOException {
        System.out.println("Clicked: " + label.getText()); // You can implement any functionality here
        String str=label.getText();
            String p[]=str.split(":");
            client.connectToServer(p[1],Integer.parseInt(p[2]));
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("room-view.fxml"));
        Parent root = loader.load();

        Client client = new Client(username);
        client.listenForServerBroadcast();

        // Get the controller instance associated with room-view.fxml
        RoomController roomController = loader.getController();
        roomController.roomInit(username,client);

        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
//            client.start();
        label.setStyle("-fx-border-color: red; -fx-padding: 5; -fx-background-color: yellow;"); // Change style on click
    }

    // Method to animate radar circles
    private void animateCircle(Circle circle, double durationInSeconds) {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(durationInSeconds), circle);
        scaleTransition.setFromX(1);
        scaleTransition.setFromY(1);
        scaleTransition.setToX(1.5);
        scaleTransition.setToY(1.5);
        scaleTransition.setCycleCount(ScaleTransition.INDEFINITE);
        scaleTransition.setAutoReverse(true);
        scaleTransition.play();
    }

    // Method to refresh the labels
//    public void refreshLabels() {
//        // Store references to the circles
//        Circle[] circles = {circle1, circle2, circle3, circle4};
//
//        // Clear the existing labels
//        labelList.clear();
//        addLabels();
//
//        // Clear all children from the radarPane
//        radarPane.getChildren().clear();
//
//        // Re-add the circles back to the radarPane
//        radarPane.getChildren().addAll(circles);
//
//        // Add the refreshed list of labels
//        radarPane.getChildren().addAll(labelList);
//    }


    // Method to refresh the labels
    @FXML
    private Button refreshButton;

    public void refreshLabels(ActionEvent event) {
        // Store references to the circles
        Circle[] circles = {circle1, circle2, circle3, circle4};

        // Clear the existing labels
        labelList.clear();
        addLabels(event);

        // Clear all children from the radarPane
        radarPane.getChildren().clear();

        // Re-add the circles back to the radarPane
        radarPane.getChildren().addAll(circles);

        // Re-add the "Refresh" button
        radarPane.getChildren().add(refreshButton);

        // Add the refreshed list of labels
        radarPane.getChildren().addAll(labelList);
    }



}
