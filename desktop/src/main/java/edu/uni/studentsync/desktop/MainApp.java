package edu.uni.studentsync.desktop;

import edu.uni.studentsync.datos.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

/** Aplicación JavaFX: abre la ventana de inicio de sesión. */
public class MainApp extends Application {

    public static final String RUTA_VISTAS = "/edu/uni/studentsync/desktop/vista/";

    @Override
    public void start(Stage stage) throws Exception {
        conIcono(stage);
        mostrarLogin(stage);
        stage.show();
    }

    @Override
    public void stop() {
        ConexionBD.cerrar();
    }

    /** Muestra la pantalla de inicio de sesión en la ventana indicada. */
    public static void mostrarLogin(Window ventana) throws IOException {
        cambiarEscena(ventana, "Login.fxml", 900, 560, "StudentSync · Iniciar sesión");
    }

    /** Reemplaza el contenido de la ventana por la vista FXML indicada y la centra. */
    public static void cambiarEscena(Window ventana, String vista, double ancho, double alto, String titulo)
            throws IOException {
        Parent raiz = FXMLLoader.load(MainApp.class.getResource(RUTA_VISTAS + vista));
        Stage stage = (Stage) ventana;
        stage.setScene(conEstilos(new Scene(raiz, ancho, alto)));
        stage.setTitle(titulo);
        stage.centerOnScreen();
    }

    /** Aplica la hoja de estilos común (estilos.css) y, si el usuario lo eligió, el tema oscuro. */
    private static Scene conEstilos(Scene escena) {
        escena.getStylesheets().add(MainApp.class.getResource(RUTA_VISTAS + "estilos.css").toExternalForm());
        Tema.aplicar(escena);
        return escena;
    }

    /** Aplica los mismos estilos a un diálogo (Alert, TextInputDialog), que abre su propia ventana. */
    public static <D extends Dialog<?>> D conEstilos(D dialogo) {
        DialogPane panel = dialogo.getDialogPane();
        panel.getStylesheets().add(MainApp.class.getResource(RUTA_VISTAS + "estilos.css").toExternalForm());
        Tema.aplicar(panel);
        conIcono((Stage) panel.getScene().getWindow());
        return dialogo;
    }

    /** Pone el icono de StudentSync (la "S" del logotipo) en la barra de título y la barra de tareas. */
    private static void conIcono(Stage stage) {
        stage.getIcons().setAll(new Image(MainApp.class.getResource(RUTA_VISTAS + "img/icono.png").toExternalForm()));
    }

    /**
     * Abre una vista FXML como ventana modal y espera a que se cierre.
     * Antes de mostrarla entrega su controlador a preparar (para pasarle datos). Devuelve el controlador.
     */
    public static <T> T abrirDialogo(Window duenio, String vista, String titulo, Consumer<T> preparar) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(RUTA_VISTAS + vista));
        Parent raiz = loader.load();
        T controlador = loader.getController();
        preparar.accept(controlador);
        Stage dialogo = new Stage();
        conIcono(dialogo);
        dialogo.initOwner(duenio);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setTitle(titulo);
        dialogo.setScene(conEstilos(new Scene(raiz)));
        dialogo.setResizable(false);
        dialogo.showAndWait();
        return controlador;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
