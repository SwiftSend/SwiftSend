package org.swiftsend.socket;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Server implements Runnable {

    private ServerSocket serverSocket;
    private int port = 8080;
    private static final int BROADCAST_PORT = 8888;

    public Server() {
        try {
            this.serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void start() {
        Thread serverThread = new Thread(this);
        serverThread.start();
        broadcastServerIP();
    }

    @Override
    public void run() {
        System.out.println("Server started on port " + port);

        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("Accepted connection from " + socket.getRemoteSocketAddress());

                ClientController clientController = new ClientController(socket);
                Thread clientThread = new Thread(clientController);
                clientThread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void broadcastServerIP() {
        new Thread(() -> {
            try (DatagramSocket broadcastSocket = new DatagramSocket()) {
                broadcastSocket.setBroadcast(true);

                String broadcastMessage = "SERVER_IP:" + InetAddress.getLocalHost().getHostAddress() + ":" + port;
                byte[] buffer = broadcastMessage.getBytes();

                DatagramPacket packet = new DatagramPacket(
                        buffer,
                        buffer.length,
                        InetAddress.getByName("255.255.255.255"),
                        BROADCAST_PORT
                );

                while (!serverSocket.isClosed()) {
                    broadcastSocket.send(packet);
                    System.out.println("Broadcasted server IP and port: " + broadcastMessage);
                    Thread.sleep(3000); // Broadcast every 3 seconds
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void close() {
        try {
            if (serverSocket != null) {
                serverSocket.close();
                System.out.println("Server closed.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
