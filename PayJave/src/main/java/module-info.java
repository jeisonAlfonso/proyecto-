module com.example.payjave {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.payjave to javafx.fxml;
    exports com.payjave;
    exports com.payjave.controller;
    opens com.payjave.controller to javafx.fxml;
    exports com.payjave.model;
    opens com.payjave.model to javafx.fxml;
}