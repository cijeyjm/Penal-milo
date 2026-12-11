package cl.duoc.penalmilo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        FXMLLoader cargador = new FXMLLoader(
                App.class.getResource("/cl/duoc/penalmilo/view/reclusos-view.fxml"));
        Parent raiz = cargador.load();
        escenario.setTitle("Penal Milo - Reclusos");
        escenario.setScene(new Scene(raiz, 1180, 700));
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
