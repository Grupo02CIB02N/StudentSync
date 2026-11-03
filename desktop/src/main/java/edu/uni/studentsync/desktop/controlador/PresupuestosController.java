package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.PresupuestoDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Presupuesto;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Controlador de Presupuestos.fxml: límites del mes por categoría (pestaña de Finanzas, HU-14). */
public class PresupuestosController {

    @FXML private Label lblMes;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private TextField txtLimite;
    @FXML private Label lblMensaje;
    @FXML private TableView<Presupuesto> tabla;
    @FXML private TableColumn<Presupuesto, String> colCategoria;
    @FXML private TableColumn<Presupuesto, String> colGastado;
    @FXML private TableColumn<Presupuesto, String> colLimite;
    @FXML private TableColumn<Presupuesto, Number> colUso;
    @FXML private TableColumn<Presupuesto, String> colEstado;

    private final PresupuestoDAO dao = new PresupuestoDAO();
    private final YearMonth mes = YearMonth.now();

    @FXML
    private void initialize() {
        String nombreMes = mes.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("es", "PE")));
        lblMes.setText("Presupuestos de " + nombreMes);
        lblMensaje.managedProperty().bind(lblMensaje.textProperty().isNotEmpty());
        colCategoria.setCellValueFactory(c -> Interfaz.texto(c.getValue().getNombreCategoria()));
        colCategoria.setCellFactory(Celdas.categoria());
        colGastado.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().getGastado())));
        colGastado.setCellFactory(Celdas.titulo());
        colLimite.setCellValueFactory(c -> Interfaz.texto(Interfaz.soles(c.getValue().getMontoLimite())));
        colUso.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().porcentajeUsado()));
        colUso.setCellFactory(Celdas.progreso(Celdas::claseUso));
        colEstado.setCellValueFactory(c -> Interfaz.texto(estado(c.getValue().porcentajeUsado())));
        colEstado.setCellFactory(Celdas.insignia(e -> switch (e) {
            case "Excedido" -> "insignia-error";
            case "En riesgo" -> "insignia-aviso";
            default -> "insignia-exito";
        }));
        cargar();
    }

    @FXML
    private void onGuardar() {
        try {
            if (cbCategoria.getValue() == null) {
                throw new IllegalArgumentException("Elija una categoría.");
            }
            dao.guardar(new Presupuesto(Sesion.getUsuario().getIdUsuario(), cbCategoria.getValue().getIdCategoria(), mes,
                    Movimiento.leerMonto(txtLimite.getText())));
            txtLimite.clear();
            lblMensaje.setText("");
            cargar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
        } catch (SQLException ex) {
            Interfaz.error("No se pudo guardar el presupuesto.", ex);
        }
    }

    @FXML
    private void onEliminar() {
        Presupuesto p = tabla.getSelectionModel().getSelectedItem();
        if (p == null) {
            lblMensaje.setText("Seleccione un presupuesto de la tabla.");
            return;
        }
        if (Interfaz.confirmar("¿Eliminar el presupuesto de " + p.getNombreCategoria() + "?")) {
            try {
                dao.eliminar(Sesion.getUsuario().getIdUsuario(), p.getIdPresupuesto());
                cargar();
            } catch (SQLException ex) {
                Interfaz.error("No se pudo eliminar el presupuesto.", ex);
            }
        }
    }

    private void cargar() {
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            cbCategoria.getItems().setAll(new CategoriaDAO().listar(idUsuario, Categoria.Ambito.Finanzas));
            tabla.getItems().setAll(dao.listar(idUsuario, mes));
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar los presupuestos.", ex);
        }
    }

    /** Estado del presupuesto según el porcentaje usado (los mismos umbrales que el color de la barra). */
    static String estado(int porcentaje) {
        return porcentaje > 100 ? "Excedido" : porcentaje >= 80 ? "En riesgo" : "Al día";
    }
}
