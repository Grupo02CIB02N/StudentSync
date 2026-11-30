package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Movimiento;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Controlador de Finanzas.fxml: movimientos del mes, totales y balance (HU-06, HU-07). */
public class FinanzasController {

    static final String TODOS_TIPOS = "Todos los tipos";
    static final String TODAS_CATEGORIAS = "Todas las categorías";
    static final String SIN_CATEGORIA = "Sin categoría";
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("es", "PE"));

    @FXML private Tab tabMovimientos;
    @FXML private Label lblMes;
    @FXML private Label lblIngresos;
    @FXML private Label lblGastos;
    @FXML private Label lblBalance;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private Label lblTablaVacia;
    @FXML private TableView<Movimiento> tabla;
    @FXML private TableColumn<Movimiento, String> colFecha;
    @FXML private TableColumn<Movimiento, String> colDescripcion;
    @FXML private TableColumn<Movimiento, String> colCategoria;
    @FXML private TableColumn<Movimiento, String> colMetodo;
    @FXML private TableColumn<Movimiento, String> colOrigen;
    @FXML private TableColumn<Movimiento, String> colTipo;
    @FXML private TableColumn<Movimiento, BigDecimal> colMonto;

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final Map<Integer, String> categorias = new HashMap<>();
    private List<Movimiento> movimientosMes = List.of();
    private YearMonth mes = YearMonth.now();
    private boolean actualizandoFiltros;

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll(TODOS_TIPOS, "Ingreso", "Gasto");
        cbTipo.setValue(TODOS_TIPOS);
        cbCategoria.getItems().setAll(TODAS_CATEGORIAS, SIN_CATEGORIA);
        cbCategoria.setValue(TODAS_CATEGORIAS);
        colFecha.setCellValueFactory(c -> Interfaz.texto(Celdas.fecha(c.getValue().getFecha())));
        colDescripcion.setCellValueFactory(c -> Interfaz.texto(c.getValue().getDescripcion()));
        colDescripcion.setCellFactory(Celdas.titulo());
        colCategoria.setCellValueFactory(c -> Interfaz.texto(nombreCategoria(c.getValue(), categorias)));
        colCategoria.setCellFactory(Celdas.categoria());
        colMetodo.setCellValueFactory(c -> Interfaz.texto(c.getValue() instanceof Gasto g ? g.getMetodoPago() : null));
        colMetodo.setCellFactory(Celdas.insignia(m -> "insignia-neutra"));
        colOrigen.setCellValueFactory(c -> Interfaz.texto(c.getValue().getOrigen().name()));
        colOrigen.setCellFactory(Celdas.insignia(o -> "Bot".equals(o) ? "insignia-bot" : "insignia-neutra"));
        colTipo.setCellValueFactory(c -> Interfaz.texto(c.getValue().getTipo()));
        colTipo.setCellFactory(Celdas.insignia(t -> "Gasto".equals(t) ? "insignia-error" : "insignia-exito"));
        colMonto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().efectoEnBalance()));
        colMonto.setCellFactory(Celdas.montoConSigno());
        tabla.setRowFactory(tv -> {
            TableRow<Movimiento> fila = new TableRow<>();
            fila.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && e.getButton() == MouseButton.PRIMARY && !fila.isEmpty()) {
                    editar(fila.getItem());
                }
            });
            return fila;
        });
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
    @FXML private void onNuevoGasto()   { abrirFormulario("Nuevo gasto", f -> f.preparar(true)); }
    @FXML private void onNuevoIngreso() { abrirFormulario("Nuevo ingreso", f -> f.preparar(false)); }

    @FXML
    private void onFiltrar() {
        if (!actualizandoFiltros) {
            aplicarFiltro();
        }
    }

    @FXML
    private void onEliminar() {
        Movimiento m = tabla.getSelectionModel().getSelectedItem();
        if (m == null) {
            Interfaz.aviso("Seleccione un movimiento de la tabla.");
            return;
        }
        if (Interfaz.confirmar("¿Eliminar " + m.getTipo().toLowerCase() + " de " + Interfaz.soles(m.getMonto()) + "?")) {
            try {
                movimientoDAO.eliminar(Sesion.getUsuario().getIdUsuario(), m.getIdMovimiento());
                cargar();
            } catch (SQLException ex) {
                Interfaz.error("No se pudo eliminar. Intente nuevamente.", ex);
            }
        }
    }

    /** Abre el formulario con los datos guardados del movimiento seleccionado. */
    private void editar(Movimiento seleccionado) {
        try {
            Movimiento original = movimientoDAO.buscar(Sesion.getUsuario().getIdUsuario(), seleccionado.getIdMovimiento());
            if (original == null) {
                cargar();
                return;
            }
            abrirFormulario(original instanceof Gasto ? "Editar gasto" : "Editar ingreso", f -> f.prepararEdicion(original));
        } catch (SQLException ex) {
            Interfaz.error("No se pudo abrir el movimiento.", ex);
        }
    }

    private void abrirFormulario(String titulo, Consumer<MovimientoFormController> preparar) {
        try {
            MovimientoFormController form = MainApp.abrirDialogo(tabla.getScene().getWindow(), "MovimientoForm.fxml",
                    titulo, preparar);
            if (form.isGuardado()) {
                cargar();
            }
        } catch (IOException ex) {
            Interfaz.error("No se pudo abrir el formulario.", ex);
        }
    }

    /** Lee los movimientos del mes y recalcula los totales. */
    private void cargar() {
        String nombreMes = mes.format(FORMATO_MES);
        lblMes.setText(Character.toUpperCase(nombreMes.charAt(0)) + nombreMes.substring(1));
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            categorias.clear();
            List<Categoria> listaCategorias = new CategoriaDAO().listar(idUsuario, Categoria.Ambito.Finanzas);
            listaCategorias.forEach(c -> categorias.put(c.getIdCategoria(), c.getNombre()));
            actualizarOpcionesCategoria(listaCategorias);
            movimientosMes = movimientoDAO.listarDelMes(idUsuario, mes);
            mostrarTotales(movimientosMes);
            aplicarFiltro();
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar los movimientos.", ex);
        }
    }

    private void actualizarOpcionesCategoria(List<Categoria> listaCategorias) {
        actualizandoFiltros = true;
        try {
            String seleccionada = cbCategoria.getValue();
            List<String> opciones = new ArrayList<>();
            opciones.add(TODAS_CATEGORIAS);
            listaCategorias.stream()
                    .map(Categoria::getNombre)
                    .filter(n -> !TODAS_CATEGORIAS.equals(n) && !SIN_CATEGORIA.equals(n))
                    .forEach(opciones::add);
            opciones.add(SIN_CATEGORIA);
            cbCategoria.getItems().setAll(opciones);
            cbCategoria.setValue(seleccionada != null && opciones.contains(seleccionada) ? seleccionada : TODAS_CATEGORIAS);
        } finally {
            actualizandoFiltros = false;
        }
    }

    private void aplicarFiltro() {
        tabla.getItems().setAll(filtrar(movimientosMes, cbTipo.getValue(), cbCategoria.getValue(), categorias));
        if (lblTablaVacia != null) {
            lblTablaVacia.setText(movimientosMes.isEmpty()
                    ? "No hay movimientos en este mes. Registra un ingreso o un gasto."
                    : "Ningún movimiento coincide con el filtro.");
        }
    }

    /** Filtra en memoria los movimientos por tipo y nombre de categoría. */
    static List<Movimiento> filtrar(List<Movimiento> movimientos, String tipo, String categoria,
                                    Map<Integer, String> categorias) {
        boolean filtrarTipo = tipo != null && !TODOS_TIPOS.equals(tipo);
        boolean filtrarCategoria = categoria != null && !TODAS_CATEGORIAS.equals(categoria);
        if (!filtrarTipo && !filtrarCategoria) {
            return List.copyOf(movimientos);
        }
        return movimientos.stream()
                .filter(m -> !filtrarTipo || tipo.equals(m.getTipo()))
                .filter(m -> !filtrarCategoria || categoria.equals(nombreCategoria(m, categorias)))
                .toList();
    }

    private static String nombreCategoria(Movimiento m, Map<Integer, String> categorias) {
        return m.getIdCategoria() == null ? SIN_CATEGORIA : categorias.getOrDefault(m.getIdCategoria(), SIN_CATEGORIA);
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
        lblIngresos.setText(Interfaz.soles(ingresos));
        lblGastos.setText(Interfaz.soles(gastos));
        lblBalance.setText(Interfaz.soles(balance));
        lblBalance.getStyleClass().setAll("label", balance.signum() < 0 ? "monto-negativo" : "monto-positivo");
    }
}
