package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.DeudaDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Deuda;
import edu.uni.studentsync.modelo.Movimiento;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseButton;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Controlador de Deudas.fxml: lo que el usuario debe y sus pagos (pestaña de Finanzas). */
public class DeudasController {

    @FXML private Label lblFormulario;
    @FXML private TextField txtAcreedor;
    @FXML private TextField txtMonto;
    @FXML private DatePicker dpVence;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelarEdicion;
    @FXML private Label lblMensaje;
    @FXML private Label lblTotal;
    @FXML private TableView<Deuda> tabla;
    @FXML private TableColumn<Deuda, String> colAcreedor;
    @FXML private TableColumn<Deuda, String> colTotal;
    @FXML private TableColumn<Deuda, String> colSaldo;
    @FXML private TableColumn<Deuda, Number> colAvance;
    @FXML private TableColumn<Deuda, String> colVence;
    @FXML private TableColumn<Deuda, String> colEstado;

    private final DeudaDAO dao = new DeudaDAO();
    private Deuda editando;

    @FXML
    private void initialize() {
        lblMensaje.managedProperty().bind(lblMensaje.textProperty().isNotEmpty());
        colAcreedor.setCellValueFactory(c -> Interfaz.texto(c.getValue().getAcreedor()));
        colAcreedor.setCellFactory(Celdas.titulo());
        colTotal.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().getMontoTotal())));
        colSaldo.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().saldo())));
        colSaldo.setCellFactory(Celdas.titulo());
        colAvance.setCellValueFactory(c -> new SimpleIntegerProperty(avance(c.getValue())));
        colAvance.setCellFactory(Celdas.progreso(p -> p >= 100 ? "uso-ok" : "avance"));
        colVence.setCellValueFactory(c -> Interfaz.texto(c.getValue().getFechaVencimiento() == null ? "Sin fecha"
                : Celdas.fecha(c.getValue().getFechaVencimiento())));
        colEstado.setCellValueFactory(c -> Interfaz.texto(c.getValue().getEstado()));
        colEstado.setCellFactory(Celdas.insignia(e -> "Pagada".equals(e) ? "insignia-exito" : "insignia-aviso"));
        tabla.setRowFactory(tv -> {
            TableRow<Deuda> fila = new TableRow<>();
            fila.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && e.getButton() == MouseButton.PRIMARY && !fila.isEmpty()) {
                    cargarParaEditar(fila.getItem());
                }
            });
            return fila;
        });
        cargar();
    }

    @FXML
    private void onGuardar() {
        try {
            int idUsuario = Sesion.getUsuario().getIdUsuario();
            if (editando != null) {
                if (!dao.actualizarDatos(idUsuario, editando.getIdDeuda(), txtAcreedor.getText(), dpVence.getValue())) {
                    lblMensaje.setText("La deuda ya no existe.");
                    limpiarFormulario();
                    cargar();
                    return;
                }
            } else {
                dao.registrar(new Deuda(idUsuario, txtAcreedor.getText(),
                        Movimiento.leerMonto(txtMonto.getText()), dpVence.getValue()));
            }
            limpiarFormulario();
            cargar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
        } catch (SQLException ex) {
            Interfaz.error("No se pudo guardar la deuda.", ex);
        }
    }

    @FXML
    private void onCancelarEdicion() {
        limpiarFormulario();
    }

    private void cargarParaEditar(Deuda seleccionada) {
        try {
            Deuda actual = dao.buscar(Sesion.getUsuario().getIdUsuario(), seleccionada.getIdDeuda());
            if (actual == null) {
                cargar();
                return;
            }
            editando = actual;
            lblFormulario.setText("Editar deuda");
            btnGuardar.setText("Guardar cambios");
            btnCancelarEdicion.setVisible(true);
            btnCancelarEdicion.setManaged(true);
            txtAcreedor.setText(actual.getAcreedor());
            txtMonto.setText(actual.getMontoTotal().toPlainString());
            txtMonto.setDisable(true);
            dpVence.setValue(actual.getFechaVencimiento());
            lblMensaje.setText("");
        } catch (SQLException ex) {
            Interfaz.error("No se pudo abrir la deuda.", ex);
        }
    }

    private void limpiarFormulario() {
        editando = null;
        lblFormulario.setText("Nueva deuda");
        btnGuardar.setText("Agregar");
        btnCancelarEdicion.setVisible(false);
        btnCancelarEdicion.setManaged(false);
        txtAcreedor.clear();
        txtMonto.clear();
        txtMonto.setDisable(false);
        dpVence.setValue(null);
        lblMensaje.setText("");
    }

    /** Pide el monto, lo valida y registra el pago (transacción: deuda + gasto). */
    @FXML
    private void onRegistrarPago() {
        Deuda d = tabla.getSelectionModel().getSelectedItem();
        if (d == null) {
            lblMensaje.setText("Seleccione una deuda de la tabla.");
            return;
        }
        TextInputDialog dialogo = MainApp.conEstilos(new TextInputDialog(d.saldo().setScale(2).toPlainString()));
        dialogo.setTitle("Registrar pago");
        dialogo.setHeaderText("Pago a " + d.getAcreedor() + " · saldo " + Interfaz.soles(d.saldo()));
        dialogo.setContentText("Monto (S/):");
        Optional<String> texto = dialogo.showAndWait();
        if (texto.isEmpty()) {
            return;
        }
        try {
            BigDecimal monto = Movimiento.leerMonto(texto.get());
            d.validarPago(monto);
            Deuda.Estado estado = dao.registrarPago(Sesion.getUsuario().getIdUsuario(), d.getIdDeuda(), monto, LocalDate.now());
            lblMensaje.setText("");
            Interfaz.aviso(estado == Deuda.Estado.Pagada ? "¡Deuda pagada por completo!"
                    : "Pago registrado. También aparece como gasto en Movimientos.");
            cargar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
        } catch (SQLException ex) {
            Interfaz.error("No se pudo registrar el pago. No se guardó ningún cambio.", ex);
        }
    }

    private void cargar() {
        try {
            List<Deuda> deudas = dao.listar(Sesion.getUsuario().getIdUsuario());
            tabla.getItems().setAll(deudas);
            BigDecimal pendiente = deudas.stream().map(Deuda::saldo).reduce(BigDecimal.ZERO, BigDecimal::add);
            lblTotal.setText("Saldo pendiente: " + Interfaz.soles(pendiente));
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar las deudas.", ex);
        }
    }

    /** Porcentaje pagado de la deuda (0 a 100). */
    static int avance(Deuda d) {
        if (d.getMontoTotal().signum() == 0) {
            return 100;
        }
        return d.getMontoPagado().multiply(BigDecimal.valueOf(100))
                .divide(d.getMontoTotal(), 0, RoundingMode.DOWN).intValue();
    }
}
