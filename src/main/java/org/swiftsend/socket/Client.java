package org.swiftsend.socket;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;


public class Client {

    private int port = 8080;
    private Socket socket;
    private String username;
    private BufferedReader input;
    private BufferedWriter output;

    public Client(String username) throws IOException {
        this.username = username;

        try {
            this.socket = new Socket("localhost", port);
            this.input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendFile() {
        try {
            output.write(username);
            output.newLine();
            output.flush();

            Scanner scanner = new Scanner(System.in);
            while(socket.isConnected()){
                String file=scanner.nextLine();
                output.write("File recieved from" +username + ": " + file);
                output.newLine();
                output.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void listenForFile() {
        new Thread(() -> {
            String fileFromGroup;

            while (socket.isConnected()) {
                try {
                    fileFromGroup = input.readLine();
                    System.out.println(fileFromGroup);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

}
