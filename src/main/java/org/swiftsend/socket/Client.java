package org.swiftsend.socket;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class Client {

    private int port = 8080;
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private String username;


    private static final String RECEIVED_FILES_FOLDER = "received_files";

    public Client(String username) throws IOException {
        this.username = username;
        System.out.println("Client "+username+" started");

        Files.createDirectories(Paths.get(RECEIVED_FILES_FOLDER));
        try{
            this.socket = new Socket("localhost", port);
            this.input = new DataInputStream(socket.getInputStream());
            this.output = new DataOutputStream(socket.getOutputStream());
        } catch(IOException e){
            e.printStackTrace();
        }



    }

    public void start() {
        sendFile();
        listenForFile();
    }

    public void sendFile() {
        new Thread(()->{

            try (Scanner scanner = new Scanner(System.in)) {
                output.writeUTF(username);
                output.flush();
                while (socket.isConnected()) {

                    String filePath = scanner.nextLine();
                    File file = new File(filePath);

                    if (!file.exists()) {
                        System.out.println("File not found, please try again.");
                        continue;
                    }
                    output.writeUTF(username);
                    output.writeUTF(file.getName());
                    output.writeLong(file.length());

                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;

                        while ((bytesRead = fis.read(buffer)) != -1) {
                            output.write(buffer, 0, bytesRead);
                        }
                        System.out.println("File sent successfully.");
                    }
                    output.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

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


                            while (remaining > 0 && (bytesRead = input.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
                                bos.write(buffer, 0, bytesRead);
                                remaining -= bytesRead;
                            }


                            bos.flush();
                            output.flush();
                            System.out.println("File received successfully: " + fileName);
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
