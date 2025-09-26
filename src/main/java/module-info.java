module com.example.ca1samuelitaire {
    requires javafx.controls;
    requires javafx.fxml;
    requires jmh.core;
    requires jdk.unsupported;  // Required by JMH

    opens com.example.ca1samuelitaire to javafx.fxml;
    exports com.example.ca1samuelitaire;
    exports com.example.ca1samuelitaire.benchmark;
}
