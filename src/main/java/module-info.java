module com.example.printlab {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens com.example.printlab to javafx.fxml;
    opens com.example.printlab.controller to javafx.fxml;

    exports com.example.printlab;

}