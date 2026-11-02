package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Movimiento;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Controlador de Finanzas.fxml: movimientos del mes, totales y balance (HU-06, HU-07). */
public class FinanzasController {

    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("es", "PE"));
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private Tab tabMovimientos;
    @FXML private Label lblMes;
    @FXML private Label lblIngresos;
    @FXML private Label lblGastos;
    @FXML private Label lblBalance;
    @FXML private TableView<Movimiento> tabla;
    @FXML private TableColumn<Movimiento, String> colFecha;
    @FXML private TableColumn<Movimiento, String> colTipo;
    @FXML private TableColumn<Movimiento, String> colCategoria;
    @FXML private TableColumn<Movimiento, String> colDescripcion;
    @FXML private TableColumn<Movimiento, String> colMetodo;
    @FXML private TableColumn<Movimiento, String> colOrigen;
    @FXML private TableColumn<Movimiento, String> colMonto;

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final Map<Integer, String> categorias = new HashMap<>();
    private YearMonth mes = YearMonth.now();

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(c -> texto(c.getValue().getFecha().format(FORMATO_FECHA)));
        colTipo.setCellValueFactory(c -> texto(c.getValue().getTipo()));
        colCategoria.setCellValueFactory(c -> texto(categorias.getOrDefault(c.getValue().getIdCategoria(), "—")));
        colDescripcion.setCellValueFactory(c -> texto(c.getValue().getDescripcion()));
        colMetodo.setCellValueFactory(c -> texto(c.getValue() instanceof Gasto g ? g.getMetodoPago() : ""));
        colOrigen.setCellValueFactory(c -> texto(c.getValue().getOrigen().name()));
        colMonto.setCellValueFactory(c -> texto(soles(c.getValue().efectoEnBalance())));
        // un pago de deuda registrado en otra pestaña también es un gasto: se recarga al volver
        tabMovimientos.selectedProperty().addListener((obs, antes, seleccionada) -> {
            if (seleccionada) {
                cargar();
            }
        });
        cargar();
    }

    @FXML private void onMesAnterior()  { mes = mes.minusMonths(1); cargar(); }
    @FXML private void onMesSiguiente() { mes = mes.plusMonths(1); cargar(); }
    @FXML private void onNuevoGasto()   { abrirFormulario(true); }
    @FXML private void onNuevoIngreso() { abrirFormulario(false); }

    @FXML
    private void onEliminar() {
        Movimiento m = tabla.getSelectionModel().getSelectedItem();
        if (m == null) {
            new Alert(Alert.AlertType.INFORMATION, "Seleccione un movimiento de la tabla.").showAndWait();
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + m.getTipo().toLowerCase() + " de " + soles(m.getMonto()) + "?", ButtonType.YES, ButtonType.NO);
        if (confirmar.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                movimientoDAO.eliminar(Sesion.getUsuario().getIdUsuario(), m.getIdMovimiento());
                cargar();
            } catch (SQLException ex) {
                error("No se pudo eliminar. Intente nuevamente.", ex);
            }
        }
    }

    private void abrirFormulario(boolean esGasto) {
        try {
            MovimientoFormController form = MainApp.abrirDialogo(tabla.getScene().getWindow(), "MovimientoForm.fxml",
                    esGasto ? "Nuevo gasto" : "Nuevo ingreso", (MovimientoFormController f) -> f.preparar(esGasto));
            if (form.isGuardado()) {
                cargar();
            }
        } catch (IOException ex) {
            error("No se pudo abrir el formulario.", ex);
        }
    }

    /** Lee los movimientos del mes y recalcula los totales. */
    private void cargar() {
        String nombreMes = mes.format(FORMATO_MES);
        lblMes.setText(Character.toUpperCase(nombreMes.charAt(0)) + nombreMes.substring(1));
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            categorias.clear();
            new CategoriaDAO().listar(idUsuario, Categoria.Ambito.Finanzas).forEach(c -> categorias.put(c.getIdCategoria(), c.getNombre()));
            List<Movimiento> lista = movimientoDAO.listarDelMes(idUsuario, mes);
            tabla.getItems().setAll(lista);
            mostrarTotales(lista);
        } catch (SQLException ex) {
            error("No se pudieron cargar los movimientos.", ex);
        }
    }

    private void mostrarTotales(List<Movimiento> lista) {
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal gastos = BigDecimal.ZERO;
        for (Movimiento m : lista) {
            if (m instanceof Gasto) {
                gastos = gastos.add(m.getMonto());
            } else {
                ingresos = ingresos.add(m.getMonto());
            }
        }
        BigDecimal balance = ingresos.subtract(gastos);
        lblIngresos.setText(soles(ingresos));
        lblGastos.setText(soles(gastos));
        lblBalance.setText(soles(balance));
        lblBalance.getStyleClass().setAll("label", balance.signum() < 0 ? "monto-negativo" : "monto-positivo");
    }

    private static SimpleStringProperty texto(String valor) {
        return new SimpleStringProperty(valor == null ? "" : valor);
    }

    private static String soles(BigDecimal monto) {
        return "S/ " + monto.setScale(2);
    }

    private void error(String mensaje, Exception ex) {
        ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
