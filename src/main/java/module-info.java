module org.example.chat_room {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.chat_room to javafx.fxml;
    exports org.example.chat_room;
}