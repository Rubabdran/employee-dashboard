module com.example.employeefx {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;


    opens com.example.employeefx to javafx.fxml;
    exports com.example.employeefx;
}