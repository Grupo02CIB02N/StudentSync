package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Movimiento de dinero. Superclase de Ingreso y Gasto.
 * Los montos usan BigDecimal para evitar errores de redondeo (guía de estilo, regla 6).
 */
public abstract class Movimiento {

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
