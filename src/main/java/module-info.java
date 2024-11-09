module org.swiftsend {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens org.swiftsend to javafx.fxml;
    exports org.swiftsend;
    exports org.swiftsend.UI;
    exports org.swiftsend.socket;
    opens org.swiftsend.UI to javafx.fxml;
    opens org.swiftsend.socket to javafx.fxml;
}