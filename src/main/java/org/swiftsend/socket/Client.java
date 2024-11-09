package org.swiftsend.socket;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import org.swiftsend.MainApplication;
import org.swiftsend.UI.NotificationController;
import org.swiftsend.UI.RoomController;
import org.swiftsend.utils.Encryptor;
import org.swiftsend.utils.InteractiveNotification;


public class Client implements Runnable {

    private final NotificationController notificationController;
    private Stage primaryStage;

    private RoomController roomController;

    public ActionEvent event;
    private int serverPort;
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private String username;
    private String key = "AbhishekAbhishek";
    private static final int BROADCAST_PORT = 8888;
    private static final HashSet<String> availableServers = new HashSet<>();

    private static final String RECEIVED_FILES_FOLDER = System.getProperty("user.home") + "\\Downloads\\/SwiftSend";
    private static final String TEMP_FILES_FOLDER = "src/temp_files";
    private Stage progressStage;
    private ProgressBar progressBar;

    public Client(String username, Stage primaryStage) throws IOException {
        this.username = username;
        this.primaryStage=primaryStage;
        System.out.println("this.primaryStage"+this.primaryStage);
        this.notificationController = new NotificationController(); // Initialize the NotificationController
        Files.createDirectories(Paths.get(RECEIVED_FILES_FOLDER));
        Files.createDirectories(Paths.get(TEMP_FILES_FOLDER));
        System.out.println("Client " + username + " started");
    }
    public void start(RoomController roomController) {
        this.roomController=roomController;
        roomController.showFiles();
        new Thread(this).start();
    }


    private boolean isServerAvailable(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000); // 2000 ms timeout
            return true; // Server is available
        } catch (IOException e) {
            return false; // Server is not available
        }
    }

    @Override
    public void run() {
        try {
            if (socket != null && socket.isClosed() == false) {
                output.writeUTF(username);
                output.flush();
                listen();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public HashSet<String> getAvailableServers() {
        HashSet<String> removedServers = new HashSet<>();
        for (String server : availableServers) {
            String p[]=server.split(":");
            if(!isServerAvailable(p[1], Integer.parseInt(p[2]))) {
                removedServers.add(server);
            }
        }
        for(String server : removedServers) {
            availableServers.remove(server);
        }
        return availableServers;
    }

    public void clearServers() {
        availableServers.clear();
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
                    availableServers.add(message);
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


    //    method to encrypt files
    private File encryptFile(File file) throws Exception {

        Encryptor encryptor=new Encryptor();
        int lastIndOfDot=file.getName().lastIndexOf(".");
        String newFileName= file.getName().substring(0,lastIndOfDot)+new Date().getTime()+file.getName().substring(lastIndOfDot);
        File encryptedFile=new File(TEMP_FILES_FOLDER, newFileName);
        return encryptor.encrypt(file,encryptedFile,key);

    }

    //    method to decrypt files
    private File decryptFile(File file) throws Exception {

        Encryptor encryptor=new Encryptor();
        File decryptedFile=new File(RECEIVED_FILES_FOLDER, file.getName());
        return encryptor.decrypt(file,decryptedFile,key);
    }


    public void encryptAndUpload (List<File> files){
        new Thread(()->{

            for (File file : files) {
                System.out.println("Uploading file: " + file.getName());
                boolean check=sendFile(file);

            }

        }).start();
    }


    public boolean sendFile(File file) {
        // Show the progress bar window

        showProgressBar(file.getName(), file.length());

        try {
            sendHome();

            if (socket.isConnected()) {
                if (!file.exists()) {
                    System.out.println("File not found, please try again.");
                    return false;
                }

//                    encrypting file
                File encryptedFile=encryptFile(file);

                output.writeUTF(username);
                output.writeUTF(encryptedFile.getName());
                output.writeLong(encryptedFile.length());
//                output.writeBoolean(isReadOnly); // true for read-only, false for editable


                try (FileInputStream fis = new FileInputStream(encryptedFile)) {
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
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Close the progress bar after sending the file
            closeProgressBar();
        }

        return true;
    }





    private void showProgressBar(String fileName, long totalFileSize) {
        Platform.runLater(() -> {
            progressStage = new Stage();
            progressStage.initStyle(StageStyle.UTILITY);
            progressStage.setAlwaysOnTop(true);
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


    public void listen() {
        new Thread(() -> {
            try {
                while (socket.isConnected()) {
                    String messageType = input.readUTF();
                    if ("MESSAGE".equals(messageType)) {
                        String message = input.readUTF();
                        System.out.println(message);
                    } else if("ALERT".equals(messageType)){
                        String serverUsername = input.readUTF();
                        String alert = input.readUTF();

                        if(serverUsername.equals(this.username)){
                            continue;
                        }
                        new InteractiveNotification("Server Terminated!!").display();
                        sendHome();
                    }else if ("FILE".equals(messageType)) {
                        String fileName = input.readUTF();
                        long fileSize = input.readLong();
                        File receivedFile = new File(TEMP_FILES_FOLDER, fileName);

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

//                            decrypting file
                            File decryptedFile=decryptFile(receivedFile);

                            System.out.println("File received successfully: " + fileName);
                            Platform.runLater(() -> notificationController.showToast("File received successfully!", 3000));

                            Platform.runLater(() -> roomController.updateReceivedFilesList());



                        }
                    }
                }
            } catch (EOFException e) {
                System.out.println("Connection closed by server.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void sendHome() throws IOException {
        Platform.runLater(() -> {
            if (primaryStage == null) {
                System.err.println("Error: primaryStage is null.");
                return; // Prevent null pointer exception
            }

            Parent homeRoot = null;
            try {
                homeRoot = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            Scene scene = new Scene(homeRoot);
            primaryStage.setScene(scene);
            primaryStage.show();
        });
    }




}
