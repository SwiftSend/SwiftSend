module org.swiftsend {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.swiftsend to javafx.fxml;
    exports org.swiftsend;
    exports org.swiftsend.UI;
    opens org.swiftsend.UI to javafx.fxml;
}