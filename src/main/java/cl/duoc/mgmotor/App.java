package cl.duoc.mgmotor;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/mgmotor/view/InventarioView.fxml"));
        Parent root = loader.load();
        stage.setTitle("Concesionaria Oficial MG Motor - Sistema de Gestión Integral");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
