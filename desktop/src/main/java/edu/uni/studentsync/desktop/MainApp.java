package edu.uni.studentsync.desktop;

import edu.uni.studentsync.datos.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

/** Aplicación JavaFX: abre la ventana de inicio de sesión. */
public class MainApp extends Application {

    public static final String RUTA_VISTAS = "/edu/uni/studentsync/desktop/vista/";

    @Override
    public void start(Stage stage) throws Exception {
        mostrarLogin(stage);
        stage.show();
    }

    @Override
    public void stop() {
        ConexionBD.cerrar();
    }

    /** Muestra la pantalla de inicio de sesión en la ventana indicada. */
    public static void mostrarLogin(Window ventana) throws IOException {
        cambiarEscena(ventana, "Login.fxml", 400, 380, "StudentSync · Iniciar sesión");
    }

    /** Reemplaza el contenido de la ventana por la vista FXML indicada y la centra. */
    public static void cambiarEscena(Window ventana, String vista, double ancho, double alto, String titulo)
            throws IOException {
        Parent raiz = FXMLLoader.load(MainApp.class.getResource(RUTA_VISTAS + vista));
        Stage stage = (Stage) ventana;
        stage.setScene(new Scene(raiz, ancho, alto));
        stage.setTitle(titulo);
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
