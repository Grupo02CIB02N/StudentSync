package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.TareaDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Tarea;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Controlador de Tareas.fxml: panel de tareas con check, dentro de Horarios (HU-05). */
public class TareasController {

    @FXML private Label lblCantidad;
    @FXML private TextField txtTitulo;
    @FXML private DatePicker dpLimite;
    @FXML private Label lblMensaje;
    @FXML private ListView<Tarea> lista;

    private final TareaDAO tareaDAO = new TareaDAO();

    @FXML
    private void initialize() {
        lblMensaje.managedProperty().bind(lblMensaje.textProperty().isNotEmpty());
        lista.setCellFactory(Celdas.lista(this::filaTarea));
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
            Interfaz.error("No se pudo guardar la tarea.", ex);
        }
    }

    @FXML
    private void onEliminar() {
        Tarea t = lista.getSelectionModel().getSelectedItem();
        if (t == null) {
            lblMensaje.setText("Seleccione una tarea de la lista.");
            return;
        }
        if (Interfaz.confirmar("¿Eliminar la tarea \"" + t.getTitulo() + "\"?")) {
            try {
                tareaDAO.eliminar(Sesion.getUsuario().getIdUsuario(), t.getIdTarea());
                cargar();
            } catch (SQLException ex) {
                Interfaz.error("No se pudo eliminar la tarea.", ex);
            }
        }
    }

    private void cargar() {
        try {
            lista.getItems().setAll(tareaDAO.listarPendientes(Sesion.getUsuario().getIdUsuario()));
            lblCantidad.setText(String.valueOf(lista.getItems().size()));
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar las tareas.", ex);
        }
    }

    private void marcar(Tarea t, boolean completada) {
        try {
            tareaDAO.marcarCompletada(Sesion.getUsuario().getIdUsuario(), t.getIdTarea(), completada);
            cargar(); // la tarea completada sale de la lista de pendientes
        } catch (SQLException ex) {
            Interfaz.error("No se pudo actualizar la tarea.", ex);
        }
    }

    /** Fila con casilla, título y una insignia con la fecha límite (roja si ya venció). */
    private Node filaTarea(Tarea t) {
        CheckBox check = new CheckBox(t.getTitulo());
        check.setWrapText(true);
        check.setMaxWidth(Double.MAX_VALUE);
        check.setOnAction(e -> marcar(t, check.isSelected()));
        HBox.setHgrow(check, Priority.ALWAYS);
        HBox fila = new HBox(8, check);
        fila.setAlignment(Pos.CENTER_LEFT);
        if (t.getFechaLimite() != null) {
            boolean vencida = t.estaVencida(LocalDateTime.now());
            String cuando = Celdas.faltan(t.getFechaLimite().toLocalDate(), LocalDate.now());
            fila.getChildren().add(Celdas.insignia(vencida ? "Vencida" : cuando,
                    vencida ? "insignia-error" : cuando.equals("Hoy") || cuando.equals("Mañana") ? "insignia-aviso" : "insignia-neutra"));
        }
        return fila;
    }
}
