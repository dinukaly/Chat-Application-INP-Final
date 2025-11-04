package org.example.chat_room;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientInitializer extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Load the login interface
        FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        Parent parent = loader.load();

        stage.setTitle("Login");
        stage.setScene(new Scene(parent, 400, 300));
        stage.setResizable(false);
        stage.show();

        // Handle window close
        stage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });

    }

    public static void main(String[] args) {
        launch(args);
    }
}
