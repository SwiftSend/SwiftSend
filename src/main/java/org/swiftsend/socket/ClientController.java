package org.swiftsend.socket;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientController implements Runnable {

    private static ArrayList<ClientController> clients = new ArrayList<>();

    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private String username;

    private void acceptClient(String username) {
        // Create and show the progress bar window
        Platform.runLater(() -> {
            Stage acceptClientStage = new Stage();
            acceptClientStage.initStyle(StageStyle.UTILITY);
            Label msg = new Label("Do you want to add " + username + "?");
            Button acceptBtn = new Button("Accept");
            Button rejectBtn = new Button("Reject");

            // Define button actions
            acceptBtn.setOnAction(event -> {
                allowClient(); // Set shouldAdd to true when Accept button is clicked
                acceptClientStage.close(); // Close the window
            });

            rejectBtn.setOnAction(event -> {
                declineClient(); // Set shouldAdd to false when Reject button is clicked
                acceptClientStage.close(); // Close the window
            });

            StackPane root = new StackPane();
            HBox buttonBox = new HBox(10, acceptBtn, rejectBtn); // 10px spacing between buttons

            // Center the buttons horizontally
            buttonBox.setStyle("-fx-alignment: center;");

            // VBox for vertical layout (Label on top, buttons below)
            VBox vbox = new VBox(20, msg, buttonBox);
            vbox.setStyle("-fx-alignment: center;");
            root.getChildren().add(vbox);
            Scene scene = new Scene(root, 450, 100);
            acceptClientStage.setScene(scene);
            acceptClientStage.show();
        });
    }

    public ClientController(Socket socket) {
        try {
            this.socket = socket;
            this.input = new DataInputStream(socket.getInputStream());
            this.output = new DataOutputStream(socket.getOutputStream());

            this.username = input.readUTF();
            acceptClient(username);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public void allowClient() {
        clients.add(this);
        System.out.println("asdf " + username);
        for (ClientController client : clients) {
            try {
                client.output.writeUTF("ACCEPT" + username);
                client.output.flush();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
        broadcast(username + " joined the room");
    }

    public void declineClient() {
        clients.add(this);
        for (ClientController client : clients) {
            try {
                client.output.writeUTF("REJECT" + username);
                client.output.flush();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
        clients.remove(this);

    }

    @Override
    public void run() {
        try {
            while (socket.isConnected()) {
                String recipientUsername = input.readUTF();
                String fileName = input.readUTF();
                long fileSize = input.readLong();

                broadcast(recipientUsername + " send file");
                if (!clients.isEmpty()) {
                    for (ClientController client : clients) {
                        if (client.username.equals((username)))
                            continue;
                        client.output.writeUTF("FILE");
                        client.output.writeUTF(fileName);
                        client.output.writeLong(fileSize);
                    }

                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    long remaining = fileSize;

                    while (remaining > 0
                            && (bytesRead = input.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
                        for (ClientController client : clients)
                            if (!client.username.equals((username)))
                                client.output.write(buffer, 0, bytesRead);
                        remaining -= bytesRead;
                    }

                    for (ClientController client : clients) {
                        if (client.username.equals((username)))
                            continue;
                        client.output.flush();
                    }
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        } finally {
            try {
                socket.close();
                clients.remove(this);
                broadcast(username + " has left the room");
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void broadcast(String message) {
        for (ClientController client : clients) {
            try {
                if (!client.username.equals(username)) {
                    client.output.writeUTF("MESSAGE");
                    client.output.writeUTF(message);
                    client.output.flush();
                }
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void close(String serverUsername) {

        new Thread(() -> {
            for (ClientController client : clients) {
                try {
                    client.output.writeUTF("ALERT");
                    client.output.writeUTF(serverUsername);
                    client.output.writeUTF("Server is closed");
                    client.output.flush();
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
            clients.clear();
        }).start();
    }
}