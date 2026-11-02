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
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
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

    private static final Locale ES = Locale.of("es", "PE");
    private static final DateTimeFormatter FORMATO_ACTIVIDAD = DateTimeFormatter.ofPattern("EEE dd/MM HH:mm", ES);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM", ES);

    @FXML private Label lblMes;
    @FXML private Label lblBalance;
    @FXML private Label lblDetalleBalance;
    @FXML private PieChart graficoGastos;
    @FXML private Label lblSinGastos;
    @FXML private ListView<String> listaActividades;
    @FXML private ListView<String> listaVencidas;
    @FXML private ListView<String> listaPresupuestos;

    @FXML
    private void initialize() {
        long inicio = System.nanoTime();
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        YearMonth mes = YearMonth.now();
        String nombreMes = mes.format(DateTimeFormatter.ofPattern("MMMM yyyy", ES));
        lblMes.setText(Character.toUpperCase(nombreMes.charAt(0)) + nombreMes.substring(1));
        try {
            mostrarBalance(new MovimientoDAO().listarDelMes(idUsuario, mes));
            mostrarGastos(new MovimientoDAO().gastoPorCategoria(idUsuario, mes));
            mostrarActividades(new ActividadDAO().listarEntre(idUsuario, LocalDateTime.now(), LocalDateTime.now().plusDays(7)));
            mostrarVencidas(new TareaDAO().listarVencidas(idUsuario));
            mostrarPresupuestos(new PresupuestoDAO().listarExcedidos(idUsuario, mes));
        } catch (SQLException ex) {
            lblBalance.setText("No disponible");
            lblDetalleBalance.setText("No se pudo conectar a la base de datos.");
            ex.printStackTrace();
        }
        // RNF-02: el Resumen debe cargar en menos de 2 s (se mide con los datos de 04_datos_carga.sql)
        System.out.printf("[RNF-02] Resumen cargado en %d ms%n", (System.nanoTime() - inicio) / 1_000_000);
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
        lblBalance.setText(soles(balance));
        lblBalance.getStyleClass().setAll("label", balance.signum() < 0 ? "monto-negativo" : "monto-positivo");
        lblDetalleBalance.setText("Ingresos " + soles(ingresos) + " · Gastos " + soles(gastos));
    }

    private void mostrarGastos(Map<String, BigDecimal> porCategoria) {
        porCategoria.forEach((categoria, total) ->
                graficoGastos.getData().add(new PieChart.Data(categoria + " (" + soles(total) + ")", total.doubleValue())));
        boolean vacio = porCategoria.isEmpty();
        graficoGastos.setVisible(!vacio);
        graficoGastos.setManaged(!vacio);
        lblSinGastos.setVisible(vacio);
        lblSinGastos.setManaged(vacio);
    }

    private void mostrarActividades(List<Actividad> actividades) {
        for (Actividad a : actividades) {
            listaActividades.getItems().add(a.getInicio().format(FORMATO_ACTIVIDAD) + " · " + a.getTipo() + " · " + a.getTitulo());
        }
    }

    private void mostrarVencidas(List<Tarea> tareas) {
        for (Tarea t : tareas) {
            listaVencidas.getItems().add(t.getTitulo() + " (venció el " + t.getFechaLimite().format(FORMATO_FECHA) + ")");
        }
    }

    private void mostrarPresupuestos(List<Presupuesto> excedidos) {
        for (Presupuesto p : excedidos) {
            listaPresupuestos.getItems().add(p.getNombreCategoria() + ": " + soles(p.getGastado()) + " de "
                    + soles(p.getMontoLimite()) + " (" + p.porcentajeUsado() + " %)");
        }
    }

    private static String soles(BigDecimal monto) {
        return "S/ " + monto.setScale(2);
    }
}
