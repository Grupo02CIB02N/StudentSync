package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/** Controlador de MovimientoForm.fxml: registra un ingreso o un gasto (HU-06, RF-02). */
public class MovimientoFormController {

    /** Límite de la columna descripcion (NVARCHAR(150) en 01_ddl.sql). */
    static final int MAX_DESCRIPCION = 150;

    @FXML private Label lblTitulo;
    @FXML private TextField txtMonto;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private TextField txtDescripcion;
    @FXML private Label lblMetodo;
    @FXML private ComboBox<String> cbMetodo;
    @FXML private Label lblMensaje;

    private boolean esGasto;
    private boolean guardado;
    private Movimiento editando; // null cuando se registra un movimiento nuevo

    /** Configura el formulario para un gasto o un ingreso y carga las categorías del usuario. */
    public void preparar(boolean esGasto) {
        this.esGasto = esGasto;
        lblTitulo.setText(esGasto ? "Nuevo gasto" : "Nuevo ingreso");
        dpFecha.setValue(LocalDate.now());
        cbMetodo.getItems().setAll(Movimiento.METODOS_PAGO);
        cbMetodo.setValue("Efectivo");
        lblMetodo.setVisible(esGasto);
        cbMetodo.setVisible(esGasto);
        try {
            cbCategoria.getItems().setAll(new CategoriaDAO().listar(Sesion.getUsuario().getIdUsuario(), Categoria.Ambito.Finanzas));
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudieron cargar las categorías.");
            ex.printStackTrace();
        }
    }

    /** Prepara el formulario con los datos actuales del movimiento para editarlo. */
    public void prepararEdicion(Movimiento original) {
        preparar(original instanceof Gasto);
        editando = original;
        lblTitulo.setText(esGasto ? "Editar gasto" : "Editar ingreso");
        txtMonto.setText(original.getMonto().toPlainString());
        dpFecha.setValue(original.getFecha());
        txtDescripcion.setText(original.getDescripcion() == null ? "" : original.getDescripcion());
        if (original.getIdCategoria() != null) {
            cbCategoria.getItems().stream()
                    .filter(c -> Integer.valueOf(c.getIdCategoria()).equals(original.getIdCategoria()))
                    .findFirst()
                    .ifPresent(cbCategoria::setValue);
        }
        if (original instanceof Gasto g && g.getMetodoPago() != null) {
            cbMetodo.setValue(g.getMetodoPago());
        }
    }

    public boolean isGuardado() { return guardado; }

    @FXML
    private void onGuardar() {
        try {
            String error = validar(txtMonto.getText(), dpFecha.getValue(), LocalDate.now(), txtDescripcion.getText());
            if (error != null) {
                throw new IllegalArgumentException(error);
            }
            if (cbCategoria.getValue() == null) {
                throw new IllegalArgumentException("Elija una categoría.");
            }
            BigDecimal monto = Movimiento.leerMonto(txtMonto.getText());
            int idUsuario = Sesion.getUsuario().getIdUsuario();
            String descripcion = txtDescripcion.getText() == null || txtDescripcion.getText().isBlank()
                    ? null : txtDescripcion.getText().trim();
            Movimiento m = esGasto ? new Gasto(idUsuario, monto, dpFecha.getValue(), descripcion, cbMetodo.getValue())
                    : new Ingreso(idUsuario, monto, dpFecha.getValue(), descripcion);
            m.setIdCategoria(cbCategoria.getValue().getIdCategoria());
            MovimientoDAO dao = new MovimientoDAO();
            if (editando != null) {
                m.setIdMovimiento(editando.getIdMovimiento());
                m.setOrigen(editando.getOrigen());
                if (!dao.actualizar(m)) {
                    lblMensaje.setText("El movimiento ya no existe.");
                    return;
                }
            } else {
                dao.registrar(m);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage()); // mensajes de validación pensados para el usuario
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudo guardar. Intente nuevamente.");
            ex.printStackTrace();
        }
    }

    /**
     * Valida los datos del formulario antes de guardar: monto positivo con hasta 2 decimales,
     * fecha no posterior a hoy y descripción dentro del límite de la BD. Devuelve el mensaje o null si es válido.
     */
    static String validar(String textoMonto, LocalDate fecha, LocalDate hoy, String descripcion) {
        if (textoMonto == null || textoMonto.isBlank()) {
            return "El monto es obligatorio.";
        }
        try {
            Movimiento.leerMonto(textoMonto);
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
        if (fecha == null) {
            return "Elija la fecha.";
        }
        if (fecha.isAfter(hoy)) {
            return "La fecha no puede ser posterior a hoy.";
        }
        if (descripcion != null && descripcion.trim().length() > MAX_DESCRIPCION) {
            return "La descripción no puede pasar de " + MAX_DESCRIPCION + " caracteres.";
        }
        return null;
    }

    @FXML
    private void onCancelar() { cerrar(); }

    private void cerrar() { ((Stage) txtMonto.getScene().getWindow()).close(); }
}
