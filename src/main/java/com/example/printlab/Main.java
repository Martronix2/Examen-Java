package com.example.printlab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/printlab/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 620);
        stage.setTitle("PrintLab 3D");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
/**package com.example.printlab3d;


 import javafx.application.Application;
 import javafx.fxml.FXMLLoader;
 import javafx.scene.Scene;
 import javafx.stage.Stage;

 public class MainApp extends Application {

@Override
public void start(Stage stage) throws Exception {
FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/printlab3d/main-view.fxml"));
Scene scene = new Scene(loader.load(), 1050, 620);
stage.setTitle("PrintLab 3D - Gestión de Pedidos de Impresión");
stage.setScene(scene);
stage.show();
}

public static void main(String[] args) {
launch(args);
}
}
 * */