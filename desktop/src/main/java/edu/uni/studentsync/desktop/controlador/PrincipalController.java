package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/** Controlador de Principal.fxml: menú, barra lateral y navegación entre las secciones. */
public class PrincipalController {

    private static final String ESTILO_BOTON = "-fx-background-color: transparent; -fx-alignment: CENTER_LEFT; -fx-padding: 8 12;";
    private static final String ESTILO_ACTIVO = "-fx-background-color: #4A6FA5; -fx-text-fill: white; "
            + "-fx-alignment: CENTER_LEFT; -fx-padding: 8 12; -fx-font-weight: bold;";

    @FXML private BorderPane raiz;
    @FXML private Label lblUsuario;
    @FXML private Button btnResumen;
    @FXML private Button btnHorarios;
    @FXML private Button btnFinanzas;

    private Map<String, Button> botones;

    @FXML
    private void initialize() {
        lblUsuario.setText("Hola, " + Sesion.getUsuario().getNombres());
        botones = Map.of("Resumen.fxml", btnResumen, "Horarios.fxml", btnHorarios, "Finanzas.fxml", btnFinanzas);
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
            MainApp.mostrarLogin(raiz.getScene().getWindow());
        } catch (IOException ex) {
            ex.printStackTrace();
            Platform.exit();
        }
    }

    @FXML private void onSalir() { Platform.exit(); }

    /** Carga una vista dentro del área central sin cambiar de ventana y marca su botón. */
    public void mostrar(String vista) {
        try {
            raiz.setCenter(FXMLLoader.load(getClass().getResource(MainApp.RUTA_VISTAS + vista)));
            botones.forEach((nombre, boton) -> boton.setStyle(nombre.equals(vista) ? ESTILO_ACTIVO : ESTILO_BOTON));
        } catch (IOException ex) {
            error("No se pudo abrir la sección.");
            ex.printStackTrace();
        }
    }

    private void error(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
