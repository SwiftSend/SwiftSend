package org.swiftsend.socket;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.net.DatagramSocket;
import java.net.DatagramPacket;


public class Client implements Runnable {

    private int serverPort;
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private String username;
    private static final int BROADCAST_PORT = 8888;
    private static final HashSet<String> availableServers = new HashSet<>();

    private static final String RECEIVED_FILES_FOLDER = "SwiftSend/received_files";

    public Client(String username) throws IOException {
        this.username = username;
        Files.createDirectories(Paths.get(RECEIVED_FILES_FOLDER));
        System.out.println("Client " + username + " started");
    }

    public void start() {
        new Thread(this).start();
//        listenForServerBroadcast();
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

    public void listenForServerBroadcast() {
        new Thread(() -> {
            try (DatagramSocket broadcastSocket = new DatagramSocket(BROADCAST_PORT)) {
                broadcastSocket.setBroadcast(true);
                byte[] buffer = new byte[256];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                System.out.println("Listening for server broadcasts...");

                while (true) {
                    broadcastSocket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("Discovered server broadcast: " + message);

                    if (message.startsWith("SERVER_IP:")) {
                        availableServers.add(message);
                        System.out.println(message);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static HashSet<String> getAvailableServers() {
        return availableServers;
    }

    public void connectToServer(String serverIP, int port) throws IOException {
        this.socket = new Socket(serverIP, port);
        this.input = new DataInputStream(socket.getInputStream());
        this.output = new DataOutputStream(socket.getOutputStream());
    }

    public void sendFile(File file) {
        new Thread(()->{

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

                        while ((bytesRead = fis.read(buffer)) != -1) {
                            System.out.println("!!!!");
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
