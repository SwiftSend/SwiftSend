package org.swiftsend.UI;

import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import org.swiftsend.socket.Client;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class RadarController {

    @FXML
    private Pane radarPane; // Reference to the Pane element

    @FXML
    private Circle circle1, circle2, circle3, circle4;

    private Client client;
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
        addLabels();

        // Bind labels to the radarPane
        radarPane.getChildren().addAll(labelList);
    }

    private void getServers(){
        s=client.getAvailableServers();
    }
    public void radarInit(String username, Client client){
        this.client=client;
        getServers();
        addLabels();
    }

    // Method to add labels dynamically to the radar pane
    private void addLabels() {
        // Create label objects and position them around the radar
        for(String str:s){
            Label box1 = createLabel(str, 370, 200);
            labelList.add(box1);
        }
    }

    // Helper method to create and return a clickable label
    private Label createLabel(String text, double x, double y) {
        Label label = new Label(text);
        label.setLayoutX(x);
        label.setLayoutY(y);
        label.setStyle("-fx-border-color: black; -fx-padding: 5; -fx-background-color: white;");

        // Set click event for label
        label.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                onLabelClick(label);  // Handle the click on this label
            }
        });

        return label;
    }

    // Event handler when a label is clicked
    private void onLabelClick(Label label) {
        System.out.println("Clicked: " + label.getText()); // You can implement any functionality here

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

    public void refreshLabels() {
        // Store references to the circles
        Circle[] circles = {circle1, circle2, circle3, circle4};

        // Clear the existing labels
        labelList.clear();
        addLabels();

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
