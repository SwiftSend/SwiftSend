package org.swiftsend.UI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.swiftsend.MainApplication;
import org.swiftsend.socket.Client;

import java.util.*;

import java.io.*;
import java.util.List;

public class RoomController {

    private Stage stage;
    private Scene scene;
    private Parent root;
    private Client client;

//    private List<String> s=new ArrayList<>();
//
//    public void getS(){
//        s= client.getAvailableServers();
//        if(s.isEmpty()) getS();
//    }

    public void roomInit(String username, Client client) throws IOException {
        this.client = client;  // Set the client instance
        client.start();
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
        if (client != null) {
            client.encryptAndUpload(files);
        } else {
            System.err.println("Client not initialized.");
        }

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

        if (client != null) {
            client.encryptAndUpload(files);
        } else {
            System.err.println("Client not initialized.");
        }

    }


//    private void encryptAndUpload(List<File> files){
//        for (File file : files) {
//            System.out.println("Uploading file: " + file.getName());
//            boolean check=client.sendFile(file);
//
//            int x=0;
//            while(x<10000)
//                x++;
//        }
//    }
}
