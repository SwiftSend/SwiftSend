package org.swiftsend.UI;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Client;
import org.swiftsend.socket.Server;

import java.awt.*;
import java.util.*;

import java.io.*;
import java.util.List;

public class RoomController {

    private Stage stage;
    private Scene scene;
    private Parent root;
    private Client client;
    private Server server;
    @FXML
    private VBox fileListContainer;  // Reference to VBox in FXML
    private Set<String> previousFiles = new HashSet<>();


    private static final String RECEIVED_FILES_FOLDER = System.getProperty("user.home") + "\\Downloads\\/SwiftSend";

//    private List<String> s=new ArrayList<>();
//
//    public void getS(){
//        s= client.getAvailableServers();
//        if(s.isEmpty()) getS();
//    }

    public void roomInit(String username, Client client,Server server) throws IOException {
        this.client = client;  // Set the client instance
        this.server = server;
        client.start(this);
//        getS();
//        if(!s.isEmpty()){
//            String str=s.get(0);
//            String p[]=str.split(":");
//            client.connectToServer(p[1],Integer.parseInt(p[2]));
////            client.start();
//        }
    }

//    public void checkBhuwan() throws IOException {
//        getS();
//        if(!s.isEmpty()){
//            String str=s.get(0);
//            String p[]=str.split(":");
//            client.connectToServer(p[1],Integer.parseInt(p[2]));
//            client.start();
//        }
//        else{
//            System.out.println("No servers");
//        }
//    }

    public void goHomeHandler(MouseEvent event) throws IOException {
        server.close();
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("main-view.fxml")));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }


//    ============ FILE UPLOAD ==============

    public void handleClick(MouseEvent event){
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("All Files","*.*"));
        List<File> files= fc.showOpenMultipleDialog(null);
        encryptAndUpload(files);

    }


    @FXML
    void handleFileOverEvent(DragEvent event)
    {

        System.out.println("Drag");
        Dragboard db = event.getDragboard();
        if (db.hasFiles())
        {
            event.acceptTransferModes(TransferMode.COPY);
        }
        else
        {
            event.consume();
        }
    }

    @FXML
    void handleFileDroppedEvent(DragEvent event)
    {

        Dragboard db = event.getDragboard();
        List<File> files = db.getFiles();
        encryptAndUpload(files);
    }


    private void encryptAndUpload(List<File> files){
        if (client != null) {
            for (File file : files) {
                System.out.println("Uploading file: " + file.getName());
                client.sendFile(file);
            }
        } else {
            System.err.println("Client not initialized.");
        }

//            StringBuilder sb = new StringBuilder();
//            try {
//
//                Encryptor encryptor=new Encryptor();
//                byte key[]="abhishekabhishek".getBytes();
//    //              converting file to string
//                BufferedReader br = new BufferedReader(new FileReader(file));
//                String line;
//                while ((line = br.readLine()) != null) {
//                    sb.append(encryptor.encrypt(line,key)).append("\n");
//                }
//
//    //                encryption process
////                get key from user must have 16 characters
////                can include spaces
////                String op=encryptor.encrypt(sb.toString(),key);
//    //                final encrypted data will be present in the op string
//
//    //            =====CODE TO UPLOAD FILE====
//
//
//    //                testing stuff
//                System.out.println(sb.toString());
//
//
//                br = new BufferedReader(new StringReader(sb.toString()));
//                StringBuilder op=new StringBuilder();
//                while ((line = br.readLine()) != null) {
//                    op.append(encryptor.decrypt(line,key)).append("\n");
//                }
////                String og= encryptor.decrypt(sb.toString(),key);
//                System.out.println(op.toString());
//
//            }catch (Exception e){
//                e.printStackTrace();
//            }


    }




    public void addReceivedFile(String fileName) {
        Platform.runLater(() -> {
            Label fileLabel = new Label(fileName);
            fileLabel.setStyle(
                    "-fx-background-color: #f4f4f4;" +
                            "-fx-padding: 10;" +
                            "-fx-border-radius: 5;" +
                            "-fx-background-radius: 5;" +
                            "-fx-font-size: 14px;"
            );
            // Set the click event handler to open the file when clicked
            fileLabel.setOnMouseClicked(event -> {
                File fileToOpen = new File(RECEIVED_FILES_FOLDER, fileName);
                if(fileToOpen.exists() && fileToOpen.isFile()){
                    openFile(fileToOpen);
                }
            });
            fileListContainer.getChildren().add(fileLabel);
        });
    }

    // Method to open the file using the system's default application
    private void openFile(File file){
        try{
            if(Desktop.isDesktopSupported()){
                Desktop desktop = Desktop.getDesktop();
                desktop.open(file);
            }
            else{
                System.out.println("System is not supported on your system");
            }
        }
        catch (IOException e) {
            e.printStackTrace();
            System.out.println("Failed to open the file" + file.getName());
        }
    }

    public void showFiles(){
        File folder = new File(RECEIVED_FILES_FOLDER);
        File[] files = folder.listFiles();


        if (files != null) {
            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            fileListContainer.getChildren().clear(); // Clear existing labels to avoid duplicates
            for (File file : files) {
                if (file.isFile()) {
                    String fileName = file.getName();


                    addReceivedFile(fileName, false);
                        previousFiles.add(fileName);

                }
            }
        }
    }

    public void updateReceivedFilesList() {
        File folder = new File(RECEIVED_FILES_FOLDER);
        File[] files = folder.listFiles();


        if (files != null) {
            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            fileListContainer.getChildren().clear(); // Clear existing labels to avoid duplicates
            for (File file : files) {
                if (file.isFile()) {
                    String fileName = file.getName();
                    boolean isNew=!previousFiles.contains(fileName);
                    if(isNew){
                        addReceivedFile(fileName, true);

//                        previousFiles.add(fileName);
                    }
                    else{
                        addReceivedFile(fileName, false);

                        previousFiles.add(fileName);
                    }


                }
            }
        }

    }
    public void addReceivedFile(String fileName, boolean isNewFile) {
        Platform.runLater(() -> {
            Label fileLabel = new Label(fileName);

            // Set the default style for all files
            String labelStyle = "-fx-padding: 10;" +
                    "-fx-border-radius: 5;" +
                    "-fx-background-radius: 5;" +
                    "-fx-font-size: 14px;";

            // If this is a newly received file, apply a different style
            if (isNewFile) {
                System.out.println(fileName + "is new file");
                labelStyle += "-fx-background-color: #474663;";  // Greenish background for new files
            }

            fileLabel.setStyle(labelStyle);

            // Set the click event handler to open the file when clicked
            fileLabel.setOnMouseClicked(event -> {
                File fileToOpen = new File(RECEIVED_FILES_FOLDER, fileName);
                if (fileToOpen.exists() && fileToOpen.isFile()) {
                    openFile(fileToOpen);
                }
            });

            // Add the label to the VBox container
            fileListContainer.getChildren().add(fileLabel);
        });
    }



}
