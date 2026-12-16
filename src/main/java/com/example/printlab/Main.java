package com.example.printlab;

import com.example.printlab.Dao.ClienteMySQLDAO;
import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.controller.MainController;
import com.example.printlab.controller.PrintLabController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    // Carga la vista principal main-view.fxml e inyecta los repositorios y controladores de dominio.
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/printlab/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 620);

        MainController controller = loader.getController();
        ClienteRepository clienteRepository = new ClienteRepository(new ClienteMySQLDAO());
        PrintLabController printLabController = new PrintLabController(clienteRepository);
        controller.inicializar(clienteRepository, printLabController);

        stage.setTitle("PrintLab 3D");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}