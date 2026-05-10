module com.example.studyplanner {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.example.studyplanner to javafx.fxml;
    opens com.example.studyplanner.controller to javafx.fxml;
    opens com.example.studyplanner.model to javafx.base;
    opens com.example.studyplanner.ui to javafx.fxml;
    
    exports com.example.studyplanner;
    exports com.example.studyplanner.controller;
    exports com.example.studyplanner.model;
    exports com.example.studyplanner.ui;
}