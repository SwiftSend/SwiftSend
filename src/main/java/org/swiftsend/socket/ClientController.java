package org.swiftsend.socket;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;


public class ClientController implements Runnable {

    private static  ArrayList<ClientController> clients = new ArrayList<>();

    private BufferedReader input;
    private BufferedWriter output;
    private Socket socket;
    private String username;

    public ClientController(Socket socket) {
        try {
            this.socket = socket;
            this.input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            this.username = input.readLine();
            clients.add(this);
            broadcast(username + " joined the room");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        String message;
        while (socket.isConnected()) {
            try {
                message = input.readLine();
                broadcast(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void broadcast(String message) {
        for (ClientController client : clients) {
            try {
                if (!client.username.equals(username)) {
                    client.output.write(message);
                    client.output.newLine();
                    client.output.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getUsername() {
        return username;
    }
}
