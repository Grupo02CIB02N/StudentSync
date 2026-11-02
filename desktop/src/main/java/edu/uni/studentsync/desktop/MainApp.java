package edu.uni.studentsync.desktop;

import edu.uni.studentsync.datos.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Aplicación JavaFX: abre la ventana de inicio de sesión. */
public class MainApp extends Application {

    public static final String RUTA_VISTAS = "/edu/uni/studentsync/desktop/vista/";

    @Override
    public void start(Stage stage) throws Exception {
        Parent raiz = FXMLLoader.load(getClass().getResource(RUTA_VISTAS + "Login.fxml"));
        stage.setScene(new Scene(raiz, 380, 320));
        stage.setTitle("StudentSync · Iniciar sesión");
        stage.show();
    }

    @Override
    public void stop() {
        ConexionBD.cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
