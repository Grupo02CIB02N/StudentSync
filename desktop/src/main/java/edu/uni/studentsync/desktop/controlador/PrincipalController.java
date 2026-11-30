package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.desktop.Iconos;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.desktop.Tema;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Controlador de Principal.fxml: menú lateral desplegable, tema y navegación entre secciones. */
public class PrincipalController {

    private static final double ANCHO_CONTRAIDA = 64;
    private static final double ANCHO_EXPANDIDA = 230;

    @FXML private BorderPane raiz;
    @FXML private VBox barraLateral;
    @FXML private Button btnAlternarBarra;
    @FXML private Label lblSeccionMenu;
    @FXML private Label lblSeccionCuenta;
    @FXML private Label lblUsuario;
    @FXML private Label lblCorreo;
    @FXML private Label lblAvatar;
    @FXML private VBox boxUsuario;
    @FXML private Button btnResumen;
    @FXML private Button btnHorarios;
    @FXML private Button btnFinanzas;
    @FXML private Button btnVincularTelegram;
    @FXML private ToggleButton tgTemaOscuro;
    @FXML private Button btnCerrarSesion;

    private Map<String, Button> botones;
    private boolean barraExpandida = false;

    @FXML
    private void initialize() {
        raiz.getProperties().put(PrincipalController.class, this);
        lblUsuario.setText(Sesion.getUsuario().getNombres());
        lblCorreo.setText(Sesion.getUsuario().getEmail());
        lblAvatar.setText(iniciales(Sesion.getUsuario().getNombres()));
        boolean oscuro = Tema.esOscuro();
        tgTemaOscuro.setSelected(oscuro);
        actualizarBotonTema(tgTemaOscuro, oscuro);
        botones = Map.of("Resumen.fxml", btnResumen, "Horarios.fxml", btnHorarios, "Finanzas.fxml", btnFinanzas);
        aplicarEstadoBarra();
        mostrar("Resumen.fxml");
    }

    @FXML private void onResumen()  { mostrar("Resumen.fxml"); }
    @FXML private void onHorarios() { mostrar("Horarios.fxml"); }
    @FXML private void onFinanzas() { mostrar("Finanzas.fxml"); }

    @FXML
    private void onAlternarBarra() {
        barraExpandida = !barraExpandida;
        aplicarEstadoBarra();
    }

    /** Cambia entre tema claro y oscuro; la elección se recuerda al volver a abrir la app. */
    @FXML
    private void onTemaOscuro() {
        boolean oscuro = tgTemaOscuro.isSelected();
        Tema.cambiar(oscuro);
        actualizarBotonTema(tgTemaOscuro, oscuro);
    }

    static String textoBotonTema(boolean oscuro) {
        return oscuro ? "Tema claro" : "Tema oscuro";
    }

    static double anchoBarra(boolean expandida) {
        return expandida ? ANCHO_EXPANDIDA : ANCHO_CONTRAIDA;
    }

    static void actualizarBotonTema(ToggleButton boton, boolean oscuro) {
        String texto = textoBotonTema(oscuro);
        boton.setText(texto);
        boton.setGraphic(oscuro ? Iconos.sol() : Iconos.luna());
        if (boton.getTooltip() != null) {
            boton.getTooltip().setText(texto);
        }
    }

    private void aplicarEstadoBarra() {
        double ancho = anchoBarra(barraExpandida);
        barraLateral.setPrefWidth(ancho);
        barraLateral.setMinWidth(ancho);
        barraLateral.getStyleClass().remove("barra-contraida");
        if (!barraExpandida) {
            barraLateral.getStyleClass().add("barra-contraida");
        }
        ContentDisplay modo = barraExpandida ? ContentDisplay.LEFT : ContentDisplay.GRAPHIC_ONLY;
        for (Labeled boton : List.of(btnAlternarBarra, btnResumen, btnHorarios, btnFinanzas, btnVincularTelegram, tgTemaOscuro)) {
            boton.setContentDisplay(modo);
        }
        if (btnAlternarBarra.getTooltip() != null) {
            btnAlternarBarra.getTooltip().setText(barraExpandida ? "Contraer menú" : "Desplegar menú");
        }
        for (Node nodo : List.of(lblSeccionMenu, lblSeccionCuenta, lblAvatar, boxUsuario)) {
            nodo.setVisible(barraExpandida);
            nodo.setManaged(barraExpandida);
        }
        HBox.setHgrow(btnCerrarSesion, javafx.scene.layout.Priority.NEVER);
    }

    @FXML
    private void onVincularTelegram() {
        try {
            String codigo = new VinculoTelegramDAO().generarCodigo(Sesion.getUsuario().getIdUsuario());
            MainApp.abrirDialogo(raiz.getScene().getWindow(), "VincularTelegram.fxml", "Vincular Telegram",
                    (VincularTelegramController c) -> c.preparar(codigo));
        } catch (SQLException ex) {
            Interfaz.error("No se pudo generar el código. Intente nuevamente.", ex);
        } catch (IOException ex) {
            Interfaz.error("No se pudo abrir la ventana.", ex);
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

    /** Carga una vista dentro del área central sin cambiar de ventana y marca su botón. */
    public void mostrar(String vista) {
        mostrar(vista, null);
    }

    /** Carga una vista dentro del área central, la prepara antes de mostrarla si hace falta y marca su botón. */
    public <T> void mostrar(String vista, Consumer<T> preparar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(MainApp.RUTA_VISTAS + vista));
            Parent contenido = loader.load();
            if (preparar != null) {
                preparar.accept(loader.getController());
            }
            raiz.setCenter(contenido);
            botones.forEach((nombre, boton) -> {
                boton.getStyleClass().remove("boton-nav-activo");
                if (nombre.equals(vista)) {
                    boton.getStyleClass().add("boton-nav-activo");
                }
            });
        } catch (IOException ex) {
            Interfaz.error("No se pudo abrir la sección.", ex);
        }
    }

    /** Iniciales para el avatar: "Estudiante Demo" → "ED". */
    static String iniciales(String nombres) {
        StringBuilder sb = new StringBuilder();
        for (String palabra : nombres.trim().split("\\s+")) {
            if (!palabra.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(palabra.charAt(0)));
            }
        }
        return sb.toString();
    }
}
