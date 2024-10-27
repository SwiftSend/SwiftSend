module org.example.swiftsend {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.swiftsend to javafx.fxml;
    exports org.example.swiftsend;
}