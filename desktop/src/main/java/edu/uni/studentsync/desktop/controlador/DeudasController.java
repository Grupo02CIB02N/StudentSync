package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.DeudaDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Deuda;
import edu.uni.studentsync.modelo.Movimiento;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/** Controlador de Deudas.fxml: lo que el usuario debe y sus pagos (pestaña de Finanzas). */
public class DeudasController {

    @FXML private TextField txtAcreedor;
    @FXML private TextField txtMonto;
    @FXML private DatePicker dpVence;
    @FXML private Label lblMensaje;
    @FXML private Label lblTotal;
    @FXML private TableView<Deuda> tabla;
    @FXML private TableColumn<Deuda, String> colAcreedor;
    @FXML private TableColumn<Deuda, String> colTotal;
    @FXML private TableColumn<Deuda, String> colPagado;
    @FXML private TableColumn<Deuda, String> colSaldo;
    @FXML private TableColumn<Deuda, String> colVence;
    @FXML private TableColumn<Deuda, String> colEstado;

    private final DeudaDAO dao = new DeudaDAO();

    @FXML
    private void initialize() {
        colAcreedor.setCellValueFactory(c -> Interfaz.texto(c.getValue().getAcreedor()));
        colTotal.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().getMontoTotal())));
        colPagado.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().getMontoPagado())));
        colSaldo.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().saldo())));
        colVence.setCellValueFactory(c -> Interfaz.texto(c.getValue().getFechaVencimiento() == null ? "—"
                : c.getValue().getFechaVencimiento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colEstado.setCellValueFactory(c -> Interfaz.texto(c.getValue().getEstado()));
        cargar();
    }

    @FXML
    private void onAgregar() {
        try {
            dao.registrar(new Deuda(Sesion.getUsuario().getIdUsuario(), txtAcreedor.getText(),
                    Movimiento.leerMonto(txtMonto.getText()), dpVence.getValue()));
            txtAcreedor.clear();
            txtMonto.clear();
            dpVence.setValue(null);
            lblMensaje.setText("");
            cargar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
        } catch (SQLException ex) {
            Interfaz.error("No se pudo guardar la deuda.", ex);
        }
    }

    /** Pide el monto, lo valida y registra el pago (transacción: deuda + gasto). */
    @FXML
    private void onRegistrarPago() {
        Deuda d = tabla.getSelectionModel().getSelectedItem();
        if (d == null) {
            lblMensaje.setText("Seleccione una deuda de la tabla.");
            return;
        }
        TextInputDialog dialogo = new TextInputDialog(d.saldo().setScale(2).toPlainString());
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
}
