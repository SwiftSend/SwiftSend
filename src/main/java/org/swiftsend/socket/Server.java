package org.swiftsend.socket;

import java.io.IOException;
import java.net.*;

public class Server implements Runnable {

    private ServerSocket serverSocket;
    private Socket socket;
    private ClientController clientController;
    private int port = 5000;
    private static final int BROADCAST_PORT = 8888;
    private String username;
    private boolean serverStopped = false;

    public Server(String username) {
        try {
            this.serverSocket = new ServerSocket(port);
            this.username = username;
        } catch (IOException e) {
            System.out.println(e.getMessage());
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
            while (!serverSocket.isClosed() && !serverStopped) {
                try {
                    Socket socket = serverSocket.accept(); // This line may throw SocketException when the socket is
                                                           // closed
                    System.out.println("Accepted connection from " + socket.getRemoteSocketAddress());
                    ClientController clientController = new ClientController(socket);
                    this.clientController = clientController;
                    Thread clientThread = new Thread(clientController);
                    clientThread.start();
                } catch (SocketException e) {
                    if (serverStopped) {
                        System.out.println("Server stopped accepting connections.");
                        break;
                    }
                    System.out.println(e.getMessage()); // Log unexpected SocketExceptions
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void broadcastServerIP() {
        new Thread(() -> {
            try (MulticastSocket broadcastSocket = new MulticastSocket()) {
                InetAddress group = InetAddress.getByName("224.0.0.2");

                String broadcastMessage = this.username + ":" + InetAddress.getLocalHost().getHostAddress() + ":"
                        + port;
                byte[] buffer = broadcastMessage.getBytes();

                // Using Inet4Address to specify a broadcast address for IPv4
                DatagramPacket packet = new DatagramPacket(
                        buffer,
                        buffer.length,
                        group, // Broadcast to all IPv4 devices on the subnet
                        BROADCAST_PORT);

                while (!serverSocket.isClosed() && !serverStopped) {
                    broadcastSocket.send(packet);
                    System.out.println("Broadcasted server IP and port: " + broadcastMessage);
                    Thread.sleep(2000);
                }
            } catch (IOException | InterruptedException e) {
                System.out.println(e.getMessage());
            }
        }).start();
    }

    public void close() {
        try {
            clientController.close(username);
            serverStopped = true;
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("Server closed.");
            }
            System.out.println("Server closed.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}