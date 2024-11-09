package org.swiftsend.UI;

import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Client;

import java.io.IOException;
import java.util.HashSet;
import java.util.Objects;

public class RadarController {

    @FXML
    private Pane radarPane; // Reference to the Pane element

    @FXML
    private Circle circle1, circle2, circle3, circle4;

    @FXML
    private Button refreshButton;
    @FXML
//    private Pane radarPane;


    private Client client;
    private String username;
    private HashSet<String> s = new HashSet<>();

    // Observable list to hold and refresh the labels
    private ObservableList<Label> labelList = FXCollections.observableArrayList();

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
    public void initialize() {
        // Initialize the radar circles' animation
        animateCircle(circle1, 1.0);
        animateCircle(circle2, 1.5);
        animateCircle(circle3, 2.0);
        animateCircle(circle4, 2.5);

        // Bind labels to the radarPane
        radarPane.getChildren().addAll(labelList);
    }

    private void getServers() {
        s = new HashSet<>( client.getAvailableServers());
    }

    public void radarInit(ActionEvent event, String username, Client client) {
        this.client = client;
        this.username = username;
        addLabels(event);
    }

    // Method to add labels dynamically around the radar pane in a circular layout
    private void addLabels(ActionEvent event) {
        getServers();
        System.out.println(s);
        int totalLabels = s.size();
        double radius = 180;  // Adjust radius as needed based on radar size
        double centerX = (radarPane.getWidth() / 2) - 15;
        double centerY = (radarPane.getHeight() / 2) + 45;
        double angleIncrement = 360.0 / totalLabels;

        int index = 0;
        for (String str : s) {
            double angle = Math.toRadians(angleIncrement * index);  // Convert angle to radians
            double x = centerX + radius * Math.cos(angle) - 30;  // Subtract half the label width for centering
            double y = centerY + radius * Math.sin(angle) - 10;  // Subtract half the label height for centering
            Label box = createLabel(event, str, x, y);
            labelList.add(box);
            index++;
        }
    }

    // Helper method to create and return a clickable label
    private Label createLabel(ActionEvent event, String text, double x, double y) {
        Label label = new Label(text);
        label.setLayoutX(x);
        label.setLayoutY(y);
//        label.setStyle("-fx-background-radius: 5px; -fx-padding: 15; -fx-background-color: #f0ece5;");

        label.setStyle(
                "-fx-background-radius: 5px;" +
                        "-fx-padding: 15;" +
                        "-fx-background-color: #f0ece5;" +
                        "-fx-font-size: 14px;" +          // Font size
                        "-fx-font-weight: bold;" +        // Font weight (e.g., bold, normal)
                        "-fx-text-fill: #333333;" +       // Font color
                        "-fx-font-family: 'Arial';"       // Font family (e.g., Arial, Helvetica)
        );


        // Set click event for label
        label.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent e) {
                try {
                    onLabelClick(event, label);  // Handle the click on this label
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        return label;
    }

    // Event handler when a label is clicked
    private void onLabelClick(ActionEvent event, Label label) throws IOException {
        System.out.println("Clicked: " + label.getText());
        String str = label.getText();
        String[] p = str.split(":");
        client.connectToServer(p[1], Integer.parseInt(p[2]));

        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("room-view.fxml"));
        Parent root = loader.load();

        RoomController roomController = loader.getController();
        roomController.roomInit(username, client);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();

        label.setStyle("-fx-border-color: red; -fx-padding: 5; -fx-background-color: yellow;");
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

    public void refreshLabels(ActionEvent event) {
        // Clear only the labels from the radarPane, leaving other elements like circles and refresh button intact
        radarPane.getChildren().removeAll(labelList);

        // Refresh the labels
        labelList.clear();
        addLabels(event);  // Adds the updated list of labels

        // Add the refreshed list of labels to radarPane
        radarPane.getChildren().addAll(labelList);
    }

}