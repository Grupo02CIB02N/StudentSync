package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.TareaDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Tarea;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Controlador de Tareas.fxml: panel de tareas con check, dentro de Horarios (HU-05). */
public class TareasController {

    @FXML private Label lblCantidad;
    @FXML private TextField txtTitulo;
    @FXML private DatePicker dpLimite;
    @FXML private Label lblMensaje;
    @FXML private CheckBox chkVerCompletadas;
    @FXML private Label lblListaVacia;
    @FXML private ListView<Tarea> lista;

    private final TareaDAO tareaDAO = new TareaDAO();

    @FXML
    private void initialize() {
        lblMensaje.managedProperty().bind(lblMensaje.textProperty().isNotEmpty());
        lista.setCellFactory(Celdas.lista(this::filaTarea, this::editar));
        cargar();
    }

    @FXML
    private void onAlternarCompletadas() {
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
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        boolean verCompletadas = chkVerCompletadas != null && chkVerCompletadas.isSelected();
        try {
            List<Tarea> tareas = verCompletadas ? tareaDAO.listarTodas(idUsuario) : tareaDAO.listarPendientes(idUsuario);
            lista.getItems().setAll(tareas);
            lblCantidad.setText(String.valueOf(contarPendientes(tareas)));
            if (lblListaVacia != null) {
                lblListaVacia.setText(verCompletadas ? "No tienes tareas registradas." : "No tienes tareas pendientes.");
            }
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar las tareas.", ex);
        }
    }

    private void marcar(Tarea t, boolean completada) {
        try {
            tareaDAO.marcarCompletada(Sesion.getUsuario().getIdUsuario(), t.getIdTarea(), completada);
            cargar();
        } catch (SQLException ex) {
            Interfaz.error("No se pudo actualizar la tarea.", ex);
        }
    }

    /** Abre un diálogo para modificar el título y la fecha límite de la tarea seleccionada. */
    private void editar(Tarea seleccionada) {
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        Tarea actual;
        try {
            actual = tareaDAO.buscar(idUsuario, seleccionada.getIdTarea());
            if (actual == null) {
                cargar();
                return;
            }
        } catch (SQLException ex) {
            Interfaz.error("No se pudo abrir la tarea.", ex);
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(lista.getScene().getWindow());
        dialogo.setTitle("Editar tarea");
        dialogo.setHeaderText(null);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        MainApp.conEstilos(dialogo);

        TextField txtEditarTitulo = new TextField(actual.getTitulo());
        DatePicker dpEditarLimite = new DatePicker(actual.getFechaLimite() == null ? null : actual.getFechaLimite().toLocalDate());
        dpEditarLimite.setPromptText("Sin fecha límite");
        dpEditarLimite.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(dpEditarLimite, Priority.ALWAYS);
        Button btnSinFecha = new Button("Sin fecha");
        btnSinFecha.setOnAction(e -> dpEditarLimite.setValue(null));

        Label lblError = new Label();
        lblError.setWrapText(true);
        lblError.getStyleClass().add("mensaje-error");
        lblError.managedProperty().bind(lblError.textProperty().isNotEmpty());

        VBox contenido = new VBox(8,
                etiquetaCampo("Título"),
                txtEditarTitulo,
                etiquetaCampo("Fecha límite"),
                new HBox(6, dpEditarLimite, btnSinFecha),
                lblError);
        contenido.setPrefWidth(340);
        dialogo.getDialogPane().setContent(contenido);

        Button btnGuardar = (Button) dialogo.getDialogPane().lookupButton(ButtonType.OK);
        btnGuardar.setText("Guardar");
        btnGuardar.getStyleClass().add("boton-primario");
        btnGuardar.addEventFilter(ActionEvent.ACTION, e -> {
            lblError.setText("");
            try {
                LocalDateTime nuevaFecha = fechaAlEditar(dpEditarLimite.getValue(), actual.getFechaLimite());
                Tarea editada = new Tarea(idUsuario, txtEditarTitulo.getText(), nuevaFecha);
                editada.setIdTarea(actual.getIdTarea());
                editada.setIdCategoria(actual.getIdCategoria());
                editada.setCompletada(actual.isCompletada());
                editada.setOrigen(actual.getOrigen());
                if (!tareaDAO.actualizar(editada)) {
                    lblError.setText("La tarea ya no existe.");
                    e.consume();
                }
            } catch (IllegalArgumentException ex) {
                lblError.setText(ex.getMessage());
                e.consume();
            } catch (SQLException ex) {
                lblError.setText("No se pudo guardar la tarea.");
                ex.printStackTrace();
                e.consume();
            }
        });

        Platform.runLater(txtEditarTitulo::requestFocus);
        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            cargar();
        }
    }

    private static Label etiquetaCampo(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("campo-etiqueta");
        return etiqueta;
    }

    /** Mantiene la hora previa si la tarea ya tenía una, o usa el final del día (23:59). */
    static LocalDateTime fechaAlEditar(LocalDate fechaElegida, LocalDateTime fechaActual) {
        if (fechaElegida == null) {
            return null;
        }
        LocalTime hora = fechaActual == null ? LocalTime.of(23, 59) : fechaActual.toLocalTime();
        return fechaElegida.atTime(hora);
    }

    /** Cuenta cuántas tareas siguen pendientes en la lista mostrada. */
    static long contarPendientes(List<Tarea> tareas) {
        return tareas.stream().filter(t -> !t.isCompletada()).count();
    }

    /** Fila con casilla, título y una insignia con la fecha límite (roja si ya venció). */
    private Node filaTarea(Tarea t) {
        CheckBox check = new CheckBox();
        check.setSelected(t.isCompletada());
        check.setOnAction(e -> marcar(t, check.isSelected()));

        Label lblTitulo = new Label(t.getTitulo());
        lblTitulo.setWrapText(true);
        lblTitulo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitulo, Priority.ALWAYS);
        if (t.isCompletada()) {
            lblTitulo.getStyleClass().add("tarea-completada");
        }

        HBox fila = new HBox(8, check, lblTitulo);
        fila.setAlignment(Pos.CENTER_LEFT);
        Tooltip.install(fila, new Tooltip("Doble clic para editar"));
        if (t.getFechaLimite() != null) {
            if (t.isCompletada()) {
                fila.getChildren().add(Celdas.insignia(Celdas.fecha(t.getFechaLimite().toLocalDate()), "insignia-neutra"));
            } else {
                boolean vencida = t.estaVencida(LocalDateTime.now());
                String cuando = Celdas.faltan(t.getFechaLimite().toLocalDate(), LocalDate.now());
                fila.getChildren().add(Celdas.insignia(vencida ? "Vencida" : cuando,
                        vencida ? "insignia-error" : cuando.equals("Hoy") || cuando.equals("Mañana") ? "insignia-aviso" : "insignia-neutra"));
            }
        }
        return fila;
    }
}
