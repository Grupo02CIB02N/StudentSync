package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.TareaDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Tarea;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Controlador de Tareas.fxml: panel de tareas con check, dentro de Horarios (HU-05). */
public class TareasController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtTitulo;
    @FXML private DatePicker dpLimite;
    @FXML private Label lblMensaje;
    @FXML private ListView<Tarea> lista;

    private final TareaDAO tareaDAO = new TareaDAO();

    @FXML
    private void initialize() {
        lista.setCellFactory(v -> new CeldaTarea());
        cargar();
    }

    @FXML
    private void onAgregar() {
        lblMensaje.setText("");
        try {
            // sin hora elegida, la fecha límite es el final de ese día
            LocalDateTime limite = dpLimite.getValue() == null ? null : dpLimite.getValue().atTime(LocalTime.of(23, 59));
            tareaDAO.registrar(new Tarea(Sesion.getUsuario().getIdUsuario(), txtTitulo.getText(), limite));
            txtTitulo.clear();
            dpLimite.setValue(null);
            cargar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
        } catch (SQLException ex) {
            error("No se pudo guardar la tarea.", ex);
        }
    }

    @FXML
    private void onEliminar() {
        Tarea t = lista.getSelectionModel().getSelectedItem();
        if (t == null) {
            lblMensaje.setText("Seleccione una tarea de la lista.");
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la tarea \"" + t.getTitulo() + "\"?",
                ButtonType.YES, ButtonType.NO);
        if (confirmar.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                tareaDAO.eliminar(Sesion.getUsuario().getIdUsuario(), t.getIdTarea());
                cargar();
            } catch (SQLException ex) {
                error("No se pudo eliminar la tarea.", ex);
            }
        }
    }

    private void cargar() {
        try {
            lista.getItems().setAll(tareaDAO.listarPendientes(Sesion.getUsuario().getIdUsuario()));
        } catch (SQLException ex) {
            error("No se pudieron cargar las tareas.", ex);
        }
    }

    private void marcar(Tarea t, boolean completada) {
        try {
            tareaDAO.marcarCompletada(Sesion.getUsuario().getIdUsuario(), t.getIdTarea(), completada);
            cargar(); // la tarea completada sale de la lista de pendientes
        } catch (SQLException ex) {
            error("No se pudo actualizar la tarea.", ex);
        }
    }

    private void error(String mensaje, Exception ex) {
        ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    /** Celda con casilla, título y fecha límite; las vencidas en rojo. */
    private class CeldaTarea extends ListCell<Tarea> {
        @Override
        protected void updateItem(Tarea t, boolean vacia) {
            super.updateItem(t, vacia);
            if (vacia || t == null) {
                setGraphic(null);
                return;
            }
            CheckBox check = new CheckBox(t.getTitulo());
            check.setWrapText(true);
            check.setOnAction(e -> marcar(t, check.isSelected()));
            VBox contenido = new VBox(2, check);
            if (t.getFechaLimite() != null) {
                Label fecha = new Label("Vence: " + t.getFechaLimite().format(FORMATO_FECHA));
                fecha.getStyleClass().add(t.estaVencida(LocalDateTime.now()) ? "tarea-vencida" : "texto-suave");
                contenido.getChildren().add(fecha);
            }
            if (t.estaVencida(LocalDateTime.now())) {
                check.getStyleClass().add("tarea-vencida");
            }
            setGraphic(contenido);
        }
    }
}
