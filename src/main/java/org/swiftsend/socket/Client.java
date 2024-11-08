package org.swiftsend.socket;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.swiftsend.UI.NotificationController;
import org.swiftsend.utils.Encryptor;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

public class Client implements Runnable {

    private NotificationController notificationController;


    private int serverPort;
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private String username;
    private String key = "AbhishekAbhishek";
    private static final int BROADCAST_PORT = 8888;
    private static final HashSet<String> availableServers = new HashSet<>();

    private static final String RECEIVED_FILES_FOLDER = "SwiftSend/received_files";
    private Stage progressStage;
    private ProgressBar progressBar;

    public Client(String username) throws IOException {
        this.username = username;
        this.notificationController = new NotificationController(); // Initialize the NotificationController
        Files.createDirectories(Paths.get(RECEIVED_FILES_FOLDER));
        System.out.println("Client " + username + " started");
    }
    public void start() {
        new Thread(this).start();
    }


    @Override
    public void run() {
        try {
            if (socket != null && socket.isConnected()) {
                output.writeUTF(username);
                output.flush();
                listenForFile();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public HashSet<String> getAvailableServers() {
        return availableServers;
    }

    public void listenForServerBroadcast() {
        new Thread(() -> {
            try (MulticastSocket broadcastSocket = new MulticastSocket(BROADCAST_PORT)) {
                InetAddress group = InetAddress.getByName("224.0.0.2");
                broadcastSocket.joinGroup(group);

                byte[] buffer = new byte[256];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                System.out.println("Listening for server broadcasts...");

                while (true) {
                    broadcastSocket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("Discovered server broadcast: " + message);

                    if (message.startsWith("SERVER_IP:")) {
//                        System.out.println(availableServers);
                        availableServers.add(message);
//                        System.out.println(message);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void connectToServer(String serverIP, int port) throws IOException {
        this.socket = new Socket(serverIP, port);
        this.input = new DataInputStream(socket.getInputStream());
        this.output = new DataOutputStream(socket.getOutputStream());
    }

//    public void sendFile(File file) {
//        // Show the progress bar window
//        showProgressBar(file.getName(), file.length());
//
//        new Thread(() -> {
//            try {
//                if (socket.isConnected()) {
//                    if (!file.exists()) {
//                        System.out.println("File not found, please try again.");
//                        return;
//                    }
//
//                    output.writeUTF(username);
//                    output.writeUTF(file.getName());
//                    output.writeLong(file.length());
//
//                    try (FileInputStream fis = new FileInputStream(file)) {
//                        byte[] buffer = new byte[4096];
//                        int bytesRead;
//                        long bytesSent = 0;
//
//                        while ((bytesRead = fis.read(buffer)) != -1) {
//                            output.write(buffer, 0, bytesRead);
//                            bytesSent += bytesRead;
//
//                            // Update the progress bar with the progress
//                            double progress = (double) bytesSent / file.length();
//                            updateProgressBar(progress);
//                        }
//                        System.out.println("File sent successfully.");
//                    }
//
//                    output.flush();
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//            } finally {
//                // Close the progress bar after sending the file
//                closeProgressBar();
//            }
//        }).start();
//    }


    public void sendFile(File file) {
        // Show the progress bar window
        showProgressBar(file.getName(), file.length());
        new Thread(() -> {
            try {
                if (socket.isConnected()) {
                    if (!file.exists()) {
                        System.out.println("File not found, please try again.");
                        return;
                    }
                    output.writeUTF(username);
                    output.writeUTF(file.getName());
                    output.writeLong(file.length());

                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        long bytesSent = 0;
                        while ((bytesRead = fis.read(buffer)) != -1) {
                            output.write(buffer, 0, bytesRead);

                            bytesSent += bytesRead; // Update bytesSent
                            // Update the progress bar with the progress
                            double progress = (double) bytesSent / file.length();
                            updateProgressBar(progress);
                        }

                        System.out.println("File sent successfully.");
                        Platform.runLater(() -> notificationController.showToast("File sent successfully!", 3000));
                    }
                    output.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                // Close the progress bar after sending the file
                closeProgressBar();
            }
        }).start();
    }






//            public void sendFile(File file) {
//                //        // Show the progress bar window
//        showProgressBar(file.getName(), file.length());
//        new Thread(() -> {
//            try {
//                if (socket.isConnected()) {
//                    if (!file.exists()) {
//                        System.out.println("File not found, please try again.");
//                        return;
//                    }
//                    output.writeUTF(username);
//                    output.writeUTF(file.getName());
//                    output.writeLong(file.length());
//
//                    try (FileInputStream fis = new FileInputStream(file)) {
//                        byte[] buffer = new byte[4096];
//                        int bytesRead;
//                        while ((bytesRead = fis.read(buffer)) != -1) {
//                            output.write(buffer, 0, bytesRead);
//                            // Update the progress bar with the progress
//                            Object bytesSent = null;
//                            double progress = (double) bytesSent / file.length();
//                            updateProgressBar(progress);
//                        }
//                        System.out.println("File sent successfully.");
//                        Platform.runLater(() -> notificationController.showToast("File sent successfully!", 3000));
//                    }
//                    output.flush();
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//            }finally {
////                // Close the progress bar after sending the file
//                closeProgressBar();
//            }
//        }).start();
//    }
    private void showProgressBar(String fileName, long totalFileSize) {
//         Create and show the progress bar window
        Platform.runLater(() -> {
            progressStage = new Stage();
            progressStage.initStyle(StageStyle.UTILITY);
            progressBar = new ProgressBar(0);
            progressBar.setMaxWidth(400);
            StackPane root = new StackPane();
            root.getChildren().add(progressBar);
            Scene scene = new Scene(root, 450, 100);

            progressStage.setScene(scene);
            progressStage.setTitle("Sending file: " + fileName);
            progressStage.show();
        });
    }

    private void updateProgressBar(double progress) {
//         Update the progress bar with the given progress value
        Platform.runLater(() -> progressBar.setProgress(progress));
    }

    private void closeProgressBar() {
        // Close the progress bar window when file sending is complete
        Platform.runLater(() -> {
            if (progressStage != null) {
                progressStage.close();
            }
        });
    }

//    public void listenForFile() {
//        new Thread(() -> {
//            try {
//                while (socket.isConnected()) {
//                    String messageType = input.readUTF();
//
//                    if ("MESSAGE".equals(messageType)) {
//                        String message = input.readUTF();
//                        System.out.println(message);
//                    } else if ("FILE".equals(messageType)) {
//                        String fileName = input.readUTF();
//                        long fileSize = input.readLong();
//
//                        File receivedFile = new File(RECEIVED_FILES_FOLDER, fileName);
//
//                        try (FileOutputStream fos = new FileOutputStream(receivedFile);
//                             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
//
//                            byte[] buffer = new byte[4096];
//                            int bytesRead;
//                            long remaining = fileSize;
//
//                            while (remaining > 0 && (bytesRead = input.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
//                                bos.write(buffer, 0, bytesRead);
//                                remaining -= bytesRead;
//                            }
//
//                            bos.flush();
//                            output.flush();
//                            System.out.println("File received successfully: " + fileName);
//                        }
//                    }
//                }
//            } catch (EOFException e) {
//                System.out.println("Connection closed by server.");
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }).start();
//    }


    public void listenForFile() {
        new Thread(() -> {
            try {
                while (socket.isConnected()) {
                    String messageType = input.readUTF();

                    if ("MESSAGE".equals(messageType)) {
                        String message = input.readUTF();
                        System.out.println(message);
                    } else if ("FILE".equals(messageType)) {
                        String fileName = input.readUTF();
                        long fileSize = input.readLong();
                        File receivedFile = new File(RECEIVED_FILES_FOLDER, fileName);

                        try (FileOutputStream fos = new FileOutputStream(receivedFile);
                             BufferedOutputStream bos = new BufferedOutputStream(fos)) {

                            byte[] buffer = new byte[4096];
                            int bytesRead;
                            long remaining = fileSize;

                            while (remaining>0 && (bytesRead=input.read(buffer,0,(int)Math.min(buffer.length,remaining)))!=1) {
                                bos.write(buffer, 0, bytesRead);
                                remaining-=bytesRead;

                            }


                            bos.flush();
                            output.flush();
                            System.out.println("File received successfully: " + fileName);
                            Platform.runLater(() -> notificationController.showToast("File received successfully!", 3000));
                        }
                    }
                }
            } catch (EOFException e) {
                System.out.println("Connection closed by server.");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }
}