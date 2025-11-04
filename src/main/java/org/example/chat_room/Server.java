package org.example.chat_room;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;

public class Server {
    private Set<ClientHandler> clientHandlers = new HashSet<>();

    public Server(int port){
        try(ServerSocket serverSocket = new ServerSocket(5000)){
            System.out.println("Server Started on port 5000");

            //accepting new client sockets and add them to the Set
            while (true){
                Socket socket = serverSocket.accept();
                System.out.println("New Client Connected!!");

                ClientHandler clientHandler = new ClientHandler(socket, this);
                clientHandlers.add(clientHandler);
                new Thread(clientHandler).start();
            }
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Server(5000);
    }

    //brodcast messages to client
    public void broadCastMessages(String message, ClientHandler sender){
        for (ClientHandler clientHandler: clientHandlers){
            if (clientHandler!=sender){
                clientHandler.sendMessage(message);
            }
        }
    }
}
