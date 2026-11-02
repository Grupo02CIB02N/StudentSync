package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/** Controlador de Principal.fxml: menú y navegación entre las secciones. */
public class PrincipalController {

    @FXML private BorderPane raiz;
    @FXML private Label lblUsuario;

    @FXML
    private void initialize() {
        lblUsuario.setText("Hola, " + Sesion.getUsuario().getNombres());
        mostrar("Resumen.fxml");
    }

    @FXML private void onResumen()  { mostrar("Resumen.fxml"); }
    @FXML private void onHorarios() { mostrar("Horarios.fxml"); }
    @FXML private void onFinanzas() { mostrar("Finanzas.fxml"); }

    @FXML
    private void onVincularTelegram() {
        try {
            String codigo = new VinculoTelegramDAO().generarCodigo(Sesion.getUsuario().getIdUsuario());
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Vincular Telegram");
            alerta.setHeaderText("Envía este mensaje al bot de StudentSync:");
            alerta.setContentText("/vincular " + codigo + "\n\nEl código vence en 10 minutos.");
            alerta.showAndWait();
        } catch (SQLException ex) {
            error("No se pudo generar el código. Intente nuevamente.");
            ex.printStackTrace();
        }
    }

    @FXML
    private void onCerrarSesion() {
        Sesion.cerrar();
        try {
            Parent login = FXMLLoader.load(getClass().getResource(MainApp.RUTA_VISTAS + "Login.fxml"));
            Stage stage = (Stage) raiz.getScene().getWindow();
            stage.setScene(new Scene(login, 380, 320));
            stage.setTitle("StudentSync · Iniciar sesión");
        } catch (IOException ex) {
            ex.printStackTrace();
            Platform.exit();
        }
    }

    @FXML private void onSalir() { Platform.exit(); }

    /** Carga una vista dentro del área central sin cambiar de ventana. */
    private void mostrar(String vista) {
        try {
            raiz.setCenter(FXMLLoader.load(getClass().getResource(MainApp.RUTA_VISTAS + vista)));
        } catch (IOException ex) {
            error("No se pudo abrir la sección.");
            ex.printStackTrace();
        }
    }

    private void error(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
