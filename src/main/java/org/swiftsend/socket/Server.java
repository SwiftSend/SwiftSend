package org.swiftsend.socket;


import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private ServerSocket serverSocket;
    int port = 8080;

    public Server(){
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            this.serverSocket = serverSocket;
        }   catch(IOException e){
            e.printStackTrace();
        }
    }

    public void start(){

        try{
            while(!serverSocket.isClosed()){
                Socket socket = serverSocket.accept();
                System.out.println("Accepted connection from " + socket.getRemoteSocketAddress());
                ClientController clientController=new ClientController(socket);
                Thread thead = new Thread(clientController);
                thead.start();
            }
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    public void close(){
        try{
            if(serverSocket!=null){
                serverSocket.close();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

}

