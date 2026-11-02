package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.desktop.Tema;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/** Controlador de Principal.fxml: menú, barra lateral y navegación entre las secciones. */
public class PrincipalController {

    @FXML private BorderPane raiz;
    @FXML private Label lblUsuario;
    @FXML private Button btnResumen;
    @FXML private Button btnHorarios;
    @FXML private Button btnFinanzas;
    @FXML private ToggleButton tgTemaOscuro;

    private Map<String, Button> botones;

    @FXML
    private void initialize() {
        lblUsuario.setText("Hola, " + Sesion.getUsuario().getNombres());
        tgTemaOscuro.setSelected(Tema.esOscuro());
        botones = Map.of("Resumen.fxml", btnResumen, "Horarios.fxml", btnHorarios, "Finanzas.fxml", btnFinanzas);
        mostrar("Resumen.fxml");
    }

    @FXML private void onResumen()  { mostrar("Resumen.fxml"); }
    @FXML private void onHorarios() { mostrar("Horarios.fxml"); }
    @FXML private void onFinanzas() { mostrar("Finanzas.fxml"); }

    /** Cambia entre tema claro y oscuro; la elección se recuerda al volver a abrir la app. */
    @FXML private void onTemaOscuro() { Tema.cambiar(tgTemaOscuro.isSelected()); }

    @FXML
    private void onVincularTelegram() {
        try {
            String codigo = new VinculoTelegramDAO().generarCodigo(Sesion.getUsuario().getIdUsuario());
            MainApp.abrirDialogo(raiz.getScene().getWindow(), "VincularTelegram.fxml", "Vincular Telegram",
                    (VincularTelegramController c) -> c.preparar(codigo));
        } catch (SQLException ex) {
            error("No se pudo generar el código. Intente nuevamente.");
            ex.printStackTrace();
        } catch (IOException ex) {
            error("No se pudo abrir la ventana.");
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
            botones.forEach((nombre, boton) -> {
                boton.getStyleClass().remove("boton-nav-activo");
                if (nombre.equals(vista)) {
                    boton.getStyleClass().add("boton-nav-activo");
                }
            });
        } catch (IOException ex) {
            error("No se pudo abrir la sección.");
            ex.printStackTrace();
        }
    }

    private void error(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
