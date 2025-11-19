package co.edu.poli.parcial.vista;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/co/edu/poli/parcial/vista/vista.fxml")
        );

        Parent root = loader.load();
        Scene scene = new Scene(root, 1200, 700); // Tamaño aumentado

        stage.setTitle("Sistema de Gestión de Vehículos - Sarah Chaves");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
//gracias por ver 