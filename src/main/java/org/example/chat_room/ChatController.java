package org.example.chat_room;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatController {
    @FXML
    public TextField messageField;
    @FXML
    public ScrollPane scPane;
    @FXML
    public VBox messageContainer;
    @FXML
    public Label statusLabel;

    private String username;
    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private Thread receiveThread;

    public void connectToServer() {
        try{
            socket = new Socket("localhost", 5000);
            writer = new PrintWriter(socket.getOutputStream(),true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            //send userName to server
            writer.println(username);

            //start receving messages in separate thread
            receiveThread = new Thread(()-> receiveMessages());
            receiveThread.start();

            Platform.runLater(()->{
                if (statusLabel != null) {
                    statusLabel.setText("Connected to server!");
                }
            });
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    //handle incoming messages
    private void receiveMessages() {
        try {
            String message;
            while ((message = reader.readLine()) != null) {
                handleReceivedMessage(message);
            }
        } catch (IOException e) {
            Platform.runLater(() -> {
                if (statusLabel != null) {
                    statusLabel.setText("Disconnected");
                }
                addMessageToChat("System", "Disconnected from server");
            });
        }

    }
    // Handle the recieved message in proper way to avoid errors
    private void handleReceivedMessage(String message) {

        Platform.runLater(() -> {
            String[] parts = message.split(": ", 2);
            if (parts.length == 2) {
                addMessageToChat(parts[0], parts[1]);
            } else {
                addMessageToChat("System", message);
            }
        });
    }

    //send messages to server
    private void sendMessageToServer(String message) {
        if (writer != null && !socket.isClosed()) {
            writer.println(message);
            addMessageToChat(username, message);
        } else {
            showError("Connection Error", "Not connected to server");
        }
    }

//add messages to text Area
    private void addMessageToChat(String sender, String message) {
        HBox messageBox = new HBox();
        messageBox.setSpacing(10);
        messageBox.setStyle(
                "-fx-alignment: center-right;-fx-padding: 5px;");

        Label nameLabel = new Label(sender + ":");
        nameLabel.setStyle("-fx-font-weight: bold;");

        Label messageLabel = new Label(message);
        messageLabel.setStyle("");

        messageBox.getChildren().addAll(nameLabel, messageLabel);
        messageContainer.getChildren().add(messageBox);

        scPane.setVvalue(1.0);
    }


    public void setUserName(String userName) {
        this.username = userName;
    }

    //get user typed messages
    public void SendTextMessage(ActionEvent actionEvent) {
        String message = messageField.getText();
        if (!message.isEmpty()) {
            sendMessageToServer(message);
            messageField.clear();
        }

    }


    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText("Connecting...");
            }
            connectToServer();
            
            // cleanup when window is closed
            if (messageContainer.getScene() != null && messageContainer.getScene().getWindow() != null) {
                Window window = messageContainer.getScene().getWindow();
                window.setOnCloseRequest(event -> {
                    shutdown();
                    Platform.exit();
                });
            }
        });
    }

    //close the all connection
    public void shutdown() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (receiveThread != null) {
                receiveThread.interrupt();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //separate error handling method
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}