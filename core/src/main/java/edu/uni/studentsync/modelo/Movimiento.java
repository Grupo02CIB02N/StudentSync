package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Movimiento de dinero. Superclase de Ingreso y Gasto.
 * Los montos usan BigDecimal para evitar errores de redondeo (guía de estilo, regla 6).
 */
public abstract class Movimiento {

    /** Valores permitidos de metodoPago (CHECK de la tabla Movimiento). */
    public static final List<String> METODOS_PAGO = List.of("Efectivo", "Tarjeta", "Transferencia", "Yape", "Plin", "Otro");
    /** Mayor monto que admite DECIMAL(10,2). */
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("99999999.99");

    private int idMovimiento;
    private final int idUsuario;
    private final BigDecimal monto;
    private final LocalDate fecha;
    private final String descripcion;
    private Integer idCategoria;
    private Origen origen = Origen.Manual;

    protected Movimiento(int idUsuario, BigDecimal monto, LocalDate fecha, String descripcion) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        this.idUsuario = idUsuario;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    /**
     * Convierte el texto de un formulario ("12.50", "12,5", "S/ 15") en un monto válido para la BD.
     * Lanza IllegalArgumentException con un mensaje para el usuario si no lo es.
     */
    public static BigDecimal leerMonto(String texto) {
        String limpio = texto == null ? "" : texto.trim().replaceFirst("(?i)^s/\\.?\\s*", "").replace(',', '.');
        BigDecimal monto;
        try {
            monto = new BigDecimal(limpio);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingrese un monto válido, por ejemplo 12.50");
        }
        if (monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (monto.scale() > 2) {
            throw new IllegalArgumentException("El monto admite como máximo 2 decimales.");
        }
        if (monto.compareTo(MONTO_MAXIMO) > 0) {
            throw new IllegalArgumentException("El monto es demasiado grande.");
        }
        return monto.setScale(2);
    }

    /** Valor de la columna tipo: 'Ingreso' o 'Gasto'. */
    public abstract String getTipo();

    /** Efecto en el balance: positivo para ingresos, negativo para gastos. */
    public abstract BigDecimal efectoEnBalance();

    public int getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(int idMovimiento) { this.idMovimiento = idMovimiento; }
    public int getIdUsuario() { return idUsuario; }
    public BigDecimal getMonto() { return monto; }
    public LocalDate getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public Origen getOrigen() { return origen; }
    public void setOrigen(Origen origen) { this.origen = origen; }
}
