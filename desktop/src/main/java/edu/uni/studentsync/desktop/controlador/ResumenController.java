package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.datos.PresupuestoDAO;
import edu.uni.studentsync.datos.TareaDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Presupuesto;
import edu.uni.studentsync.modelo.Tarea;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador de Resumen.fxml (HU-07): balance del mes, gasto por categoría, próximas actividades,
 * tareas vencidas y presupuestos excedidos. Mide su tiempo de carga (RNF-02).
 */
public class ResumenController {

    /** Colores del gráfico de dona; la leyenda usa los mismos. */
    static final String[] PALETA_GRAFICO = {"#00AEC4", "#22C55E", "#F59E0B", "#EF4444", "#3B82F6", "#A855F7", "#EC4899", "#84CC16"};
    private static final Locale ES = Locale.of("es", "PE");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private Label lblSaludo;
    @FXML private Label lblMes;
    @FXML private Label lblBalance;
    @FXML private Label lblIngresos;
    @FXML private Label lblGastos;
    @FXML private PieChart graficoGastos;
    @FXML private Circle huecoDona;
    @FXML private Label lblTotalGastos;
    @FXML private VBox leyendaGastos;
    @FXML private HBox panelGastos;
    @FXML private Label lblSinGastos;
    @FXML private ListView<Actividad> listaActividades;
    @FXML private ListView<Tarea> listaVencidas;
    @FXML private ListView<Presupuesto> listaPresupuestos;

    @FXML
    private void initialize() {
        long inicio = System.nanoTime();
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        YearMonth mes = YearMonth.now();
        String nombreMes = mes.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", ES));
        lblSaludo.setText(saludo(LocalTime.now()) + ", " + Sesion.getUsuario().getNombres().split(" ")[0]);
        lblMes.setText("Así va tu " + nombreMes + ".");
        // el hueco de la dona crece con el gráfico
        huecoDona.radiusProperty().bind(Bindings.min(graficoGastos.widthProperty(), graficoGastos.heightProperty()).multiply(0.27));
        listaActividades.setCellFactory(Celdas.lista(this::filaActividad, this::abrirEnHorarios));
        listaVencidas.setCellFactory(Celdas.lista(this::filaTarea));
        listaPresupuestos.setCellFactory(Celdas.lista(this::filaPresupuesto));
        try {
            mostrarBalance(new MovimientoDAO().listarDelMes(idUsuario, mes));
            mostrarGastos(new MovimientoDAO().gastoPorCategoria(idUsuario, mes));
            listaActividades.getItems().setAll(new ActividadDAO().listarEntre(idUsuario, LocalDateTime.now(), LocalDateTime.now().plusDays(7)));
            listaVencidas.getItems().setAll(new TareaDAO().listarVencidas(idUsuario));
            listaPresupuestos.getItems().setAll(new PresupuestoDAO().listarExcedidos(idUsuario, mes));
        } catch (SQLException ex) {
            lblBalance.setText("No disponible");
            lblMes.setText("No se pudo conectar a la base de datos.");
            ex.printStackTrace();
        }
        // RNF-02: el Resumen debe cargar en menos de 2 s (se mide con los datos de 04_datos_carga.sql)
        System.out.printf("[RNF-02] Resumen cargado en %d ms%n", (System.nanoTime() - inicio) / 1_000_000);
    }

    /** "Buenos días" (05:00-11:59), "Buenas tardes" (12:00-18:59) o "Buenas noches" (19:00-04:59). */
    static String saludo(LocalTime hora) {
        int h = hora.getHour();
        if (h >= 5 && h < 12) {
            return "Buenos días";
        }
        return h >= 12 && h < 19 ? "Buenas tardes" : "Buenas noches";
    }

    private void mostrarBalance(List<Movimiento> movimientos) {
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal gastos = BigDecimal.ZERO;
        for (Movimiento m : movimientos) {
            if (m instanceof Gasto) {
                gastos = gastos.add(m.getMonto());
            } else {
                ingresos = ingresos.add(m.getMonto());
            }
        }
        BigDecimal balance = ingresos.subtract(gastos);
        lblBalance.setText(Interfaz.soles(balance));
        lblBalance.getStyleClass().setAll("label", balance.signum() < 0 ? "monto-negativo" : "monto-positivo");
        lblIngresos.setText(Interfaz.soles(ingresos));
        lblGastos.setText(Interfaz.soles(gastos));
    }

    /** Dona con un color por categoría y una leyenda con monto y porcentaje. */
    private void mostrarGastos(Map<String, BigDecimal> porCategoria) {
        BigDecimal total = porCategoria.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        int i = 0;
        for (Map.Entry<String, BigDecimal> e : porCategoria.entrySet()) {
            String color = PALETA_GRAFICO[i++ % PALETA_GRAFICO.length];
            PieChart.Data dato = new PieChart.Data(e.getKey(), e.getValue().doubleValue());
            graficoGastos.getData().add(dato);
            dato.getNode().setStyle("-fx-pie-color: " + color + ";");
            leyendaGastos.getChildren().add(filaLeyenda(e.getKey(), e.getValue(), total, color));
        }
        lblTotalGastos.setText(Interfaz.soles(total));
        boolean vacio = porCategoria.isEmpty();
        panelGastos.setVisible(!vacio);
        panelGastos.setManaged(!vacio);
        lblSinGastos.setVisible(vacio);
        lblSinGastos.setManaged(vacio);
    }

    private static Node filaLeyenda(String categoria, BigDecimal monto, BigDecimal total, String color) {
        Label nombre = new Label(categoria);
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        Label porcentaje = new Label(porcentaje(monto, total) + " %");
        porcentaje.getStyleClass().add("texto-pequeno");
        Label soles = new Label(Interfaz.soles(monto));
        soles.getStyleClass().add("celda-titulo");
        soles.setMinWidth(Region.USE_PREF_SIZE); // si falta espacio se acorta el nombre, nunca el monto
        porcentaje.setMinWidth(Region.USE_PREF_SIZE);
        HBox fila = new HBox(8, new Circle(5, Color.web(color)), nombre, espacio, soles, porcentaje);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    /** Parte de un total en porcentaje entero (0 si el total es cero). */
    static int porcentaje(BigDecimal parte, BigDecimal total) {
        return total.signum() == 0 ? 0
                : parte.multiply(BigDecimal.valueOf(100)).divide(total, 0, RoundingMode.HALF_UP).intValue();
    }

    /** Actividad: chip con la fecha, barra de su color, título y horario. */
    private Node filaActividad(Actividad a) {
        Label dia = new Label(String.valueOf(a.getInicio().getDayOfMonth()));
        dia.getStyleClass().add("fecha-chip-dia");
        Label semana = new Label(a.getInicio().format(DateTimeFormatter.ofPattern("EEE", ES)).replace(".", "").toUpperCase(ES));
        semana.getStyleClass().add("fecha-chip-mes");
        VBox chip = new VBox(dia, semana);
        chip.getStyleClass().add("fecha-chip");
        Region barra = new Region();
        barra.getStyleClass().add("barra-color");
        barra.setStyle("-fx-background-color: " + ColoresActividad.colorDe(a) + ";");
        Label titulo = new Label(a.getTitulo());
        titulo.getStyleClass().add("celda-titulo");
        Label detalle = new Label(a.getInicio().format(FORMATO_HORA) + " – " + a.getFin().format(FORMATO_HORA) + " · " + a.getTipo());
        detalle.getStyleClass().add("texto-pequeno");
        HBox fila = new HBox(12, chip, barra, new VBox(2, titulo, detalle));
        fila.setAlignment(Pos.CENTER_LEFT);
        Tooltip.install(fila, new Tooltip("Doble clic para ver en Horarios"));
        return fila;
    }

    /** Navega a Horarios en la semana de la actividad seleccionada con doble clic. */
    private void abrirEnHorarios(Actividad a) {
        if (a == null || listaActividades.getScene() == null) {
            return;
        }
        if (listaActividades.getScene().getRoot().getProperties().get(PrincipalController.class) instanceof PrincipalController principal) {
            LocalDate fecha = a.getInicio().toLocalDate();
            principal.mostrar("Horarios.fxml", (HorariosController h) -> h.irAFecha(fecha));
        }
    }

    private Node filaTarea(Tarea t) {
        Label titulo = new Label(t.getTitulo());
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox fila = new HBox(8, titulo, espacio,
                Celdas.insignia("Venció " + Celdas.fecha(t.getFechaLimite().toLocalDate()), "insignia-error"));
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    private Node filaPresupuesto(Presupuesto p) {
        Label nombre = new Label(p.getNombreCategoria());
        nombre.getStyleClass().add("celda-titulo");
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        Label montos = new Label(Interfaz.soles(p.getGastado()) + " de " + Interfaz.soles(p.getMontoLimite()));
        montos.getStyleClass().add("texto-pequeno");
        ProgressBar barra = new ProgressBar(1);
        barra.setMaxWidth(Double.MAX_VALUE);
        barra.getStyleClass().add(Celdas.claseUso(p.porcentajeUsado()));
        return new VBox(6, new HBox(8, nombre, espacio, montos), barra);
    }
}
