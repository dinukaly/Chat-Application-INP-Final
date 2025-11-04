package org.example.chat_room;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {
    public TextField usernameField;

    public void handleLogin(ActionEvent actionEvent) {
        String userName = usernameField.getText();

        if (userName.isEmpty()){
            showAlert("Error", "Please Enter valid username!", Alert.AlertType.ERROR);
            return;
        }

        try {
            //loading chat view
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("chat-view.fxml"));
            Parent parent = fxmlLoader.load();

            // Get the controller from FXML loader
            ChatController chatController = fxmlLoader.getController();
            chatController.setUserName(userName);

            Stage stage = new Stage();
            stage.setTitle(userName);
            stage.setScene(new Scene(parent));

            // Close login window and show chat window
            Stage loginStage = (Stage) usernameField.getScene().getWindow();
            loginStage.close();

            stage.show();

            // Connect to server
            chatController.connectToServer();

        }catch (IOException e){
            showAlert("Failed load the chat",e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }



    //handling alerts
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}