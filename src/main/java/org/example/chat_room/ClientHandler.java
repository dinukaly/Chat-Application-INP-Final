package org.example.chat_room;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String clientName;
    private Server server;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;

        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            //get username from client
            clientName = reader.readLine();

            System.out.println(clientName + " Joined to the chat");
            server.broadCastMessages(clientName + "joined the chat", this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        String message;
        try {
            while ((message = reader.readLine()) != null) {
                System.out.println(clientName + ": " + message);
                server.broadCastMessages(clientName + ": " + message, this);
            }
        } catch (IOException e) {
            System.out.println(clientName + " disconnected.");
        } finally {
            try {
                socket.close();
                //server.removeClient(this);
                server.broadCastMessages(clientName + " left the chat.", this);
            } catch (IOException e) {
                System.err.println("error closing socket: " + e.getMessage());
            }
        }

    }

    //send the message
    public void sendMessage(String message){
        writer.println(message);
    }
}
