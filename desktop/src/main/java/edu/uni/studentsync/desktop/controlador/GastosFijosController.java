package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.GastoFijoDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.GastoFijo;
import edu.uni.studentsync.modelo.Movimiento;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Controlador de GastosFijos.fxml: compromisos mensuales (pestaña de Finanzas). */
public class GastosFijosController {

    @FXML private Label lblFormulario;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtMonto;
    @FXML private TextField txtDia;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelarEdicion;
    @FXML private Label lblMensaje;
    @FXML private Label lblTotal;
    @FXML private TableView<GastoFijo> tabla;
    @FXML private TableColumn<GastoFijo, String> colDescripcion;
    @FXML private TableColumn<GastoFijo, String> colCategoria;
    @FXML private TableColumn<GastoFijo, String> colDia;
    @FXML private TableColumn<GastoFijo, String> colProximo;
    @FXML private TableColumn<GastoFijo, String> colFaltan;
    @FXML private TableColumn<GastoFijo, String> colMonto;

    private final GastoFijoDAO dao = new GastoFijoDAO();
    private final Map<Integer, String> categorias = new HashMap<>();
    private GastoFijo editando;

    @FXML
    private void initialize() {
        lblMensaje.managedProperty().bind(lblMensaje.textProperty().isNotEmpty());
        colDescripcion.setCellValueFactory(c -> Interfaz.texto(c.getValue().getDescripcion()));
        colDescripcion.setCellFactory(Celdas.titulo());
        colCategoria.setCellValueFactory(c -> Interfaz.texto(categorias.getOrDefault(c.getValue().getIdCategoria(), "Sin categoría")));
        colCategoria.setCellFactory(Celdas.categoria());
        colDia.setCellValueFactory(c -> Interfaz.texto("Día " + c.getValue().getDiaPago()));
        colProximo.setCellValueFactory(c -> Interfaz.texto(Celdas.fecha(proximoPago(c.getValue()))));
        colFaltan.setCellValueFactory(c -> Interfaz.texto(Celdas.faltan(proximoPago(c.getValue()), LocalDate.now())));
        colFaltan.setCellFactory(Celdas.insignia(f -> f.equals("Hoy") || f.equals("Mañana") || f.matches("En [23] días")
                ? "insignia-aviso" : "insignia-neutra"));
        colMonto.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().getMonto())));
        colMonto.setCellFactory(Celdas.titulo());
        tabla.setRowFactory(tv -> {
            TableRow<GastoFijo> fila = new TableRow<>();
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
            int dia;
            try {
                dia = Integer.parseInt(txtDia.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("El día de pago debe ser un número de 1 a 31.");
            }
            int idUsuario = Sesion.getUsuario().getIdUsuario();
            GastoFijo g = new GastoFijo(idUsuario, txtDescripcion.getText(), Movimiento.leerMonto(txtMonto.getText()), dia);
            g.setIdCategoria(cbCategoria.getValue() == null ? null : cbCategoria.getValue().getIdCategoria());
            if (editando != null) {
                g.setIdGastoFijo(editando.getIdGastoFijo());
                if (!dao.actualizar(g)) {
                    lblMensaje.setText("El gasto fijo ya no existe.");
                    limpiarFormulario();
                    cargar();
                    return;
                }
            } else {
                dao.registrar(g);
            }
            limpiarFormulario();
            cargar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
        } catch (SQLException ex) {
            Interfaz.error("No se pudo guardar el gasto fijo.", ex);
        }
    }

    @FXML
    private void onCancelarEdicion() {
        limpiarFormulario();
    }

    @FXML
    private void onQuitar() {
        GastoFijo g = tabla.getSelectionModel().getSelectedItem();
        if (g == null) {
            lblMensaje.setText("Seleccione un gasto fijo de la tabla.");
            return;
        }
        if (Interfaz.confirmar("¿Quitar \"" + g.getDescripcion() + "\" de tus gastos fijos?")) {
            try {
                dao.desactivar(Sesion.getUsuario().getIdUsuario(), g.getIdGastoFijo());
                if (editando != null && editando.getIdGastoFijo() == g.getIdGastoFijo()) {
                    limpiarFormulario();
                }
                cargar();
            } catch (SQLException ex) {
                Interfaz.error("No se pudo quitar el gasto fijo.", ex);
            }
        }
    }

    private void cargarParaEditar(GastoFijo seleccionado) {
        try {
            GastoFijo actual = dao.buscar(Sesion.getUsuario().getIdUsuario(), seleccionado.getIdGastoFijo());
            if (actual == null) {
                cargar();
                return;
            }
            editando = actual;
            lblFormulario.setText("Editar gasto fijo");
            btnGuardar.setText("Guardar cambios");
            btnCancelarEdicion.setVisible(true);
            btnCancelarEdicion.setManaged(true);
            txtDescripcion.setText(actual.getDescripcion());
            txtMonto.setText(actual.getMonto().toPlainString());
            txtDia.setText(String.valueOf(actual.getDiaPago()));
            cbCategoria.setValue(null);
            if (actual.getIdCategoria() != null) {
                cbCategoria.getItems().stream()
                        .filter(c -> Integer.valueOf(c.getIdCategoria()).equals(actual.getIdCategoria()))
                        .findFirst()
                        .ifPresent(cbCategoria::setValue);
            }
            lblMensaje.setText("");
        } catch (SQLException ex) {
            Interfaz.error("No se pudo abrir el gasto fijo.", ex);
        }
    }

    private void limpiarFormulario() {
        editando = null;
        lblFormulario.setText("Nuevo gasto fijo");
        btnGuardar.setText("Agregar");
        btnCancelarEdicion.setVisible(false);
        btnCancelarEdicion.setManaged(false);
        txtDescripcion.clear();
        txtMonto.clear();
        txtDia.clear();
        cbCategoria.setValue(null);
        lblMensaje.setText("");
    }

    private void cargar() {
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            List<Categoria> lista = new CategoriaDAO().listar(idUsuario, Categoria.Ambito.Finanzas);
            categorias.clear();
            lista.forEach(c -> categorias.put(c.getIdCategoria(), c.getNombre()));
            cbCategoria.getItems().setAll(lista);
            List<GastoFijo> gastos = dao.listar(idUsuario);
            tabla.getItems().setAll(gastos);
            BigDecimal total = gastos.stream().map(GastoFijo::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
            lblTotal.setText("Total mensual: " + Interfaz.soles(total));
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar los gastos fijos.", ex);
        }
    }

    /** Fecha del próximo pago: este mes si aún no pasó el día, si no el mes siguiente. */
    private static LocalDate proximoPago(GastoFijo g) {
        LocalDate hoy = LocalDate.now();
        LocalDate esteMes = g.fechaDePago(YearMonth.from(hoy));
        return esteMes.isBefore(hoy) ? g.fechaDePago(YearMonth.from(hoy).plusMonths(1)) : esteMes;
    }
}
