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
import org.swiftsend.socket.Server;
import org.swiftsend.utils.Encryptor;

import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class RoomController {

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

    public void create(ActionEvent event) throws IOException {
        Server server=new Server();
        System.out.println("Server created");
        server.start();
        root = FXMLLoader.load(Objects.requireNonNull(MainApplication.class.getResource("connected-uesrs-view.fxml")));
        stage = (Stage)((Node) event.getSource()).getScene().getWindow();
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
        for(File file:files) {
            StringBuilder sb = new StringBuilder();
            try {

    //              converting file to string
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }

    //                encryption process
                Encryptor encryptor=new Encryptor();
//                get key from user must have 16 characters
//                can include spaces
                byte key[]="abhishekabhishek".getBytes();
                String op=encryptor.encrypt(sb.toString(),key);
    //                final encrypted data will be present in the op string

    //            =====CODE TO UPLOAD FILE====


    //                testing stuff
                System.out.println(op);
                String og= encryptor.decrypt(op,key);
                System.out.println(og);

            }catch (Exception e){
                e.printStackTrace();
            }

        }
    }
}
