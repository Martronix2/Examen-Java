module com.example.printlab {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens com.example.printlab to javafx.fxml;
    opens com.example.printlab.controller to javafx.fxml;

    exports com.example.printlab;
    exports com.example.printlab.model;
    exports com.example.printlab.controller;
    exports com.example.printlab.Dao;
    exports com.example.printlab.Repository;
    exports com.example.printlab.exception;
}