package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dinero que el usuario debe a alguien (tabla Deuda). */
public class Deuda {

    /** Estado de la deuda (CHECK estado). */
    public enum Estado { Pendiente, Pagada }

    private int idDeuda;
    private final int idUsuario;
    private final String acreedor;
    private final BigDecimal montoTotal;
    private BigDecimal montoPagado = BigDecimal.ZERO;
    private final LocalDate fechaVencimiento;
    private Estado estado = Estado.Pendiente;

    public Deuda(int idUsuario, String acreedor, BigDecimal montoTotal, LocalDate fechaVencimiento) {
        if (acreedor == null || acreedor.isBlank()) {
            throw new IllegalArgumentException("Indique a quién le debe.");
        }
        if (montoTotal == null || montoTotal.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        this.idUsuario = idUsuario;
        this.acreedor = acreedor.trim();
        this.montoTotal = montoTotal;
        this.fechaVencimiento = fechaVencimiento;
    }

    /** Lo que falta pagar. */
    public BigDecimal saldo() { return montoTotal.subtract(montoPagado); }

    /** Valida un pago antes de registrarlo: mayor que cero y no más que el saldo. */
    public void validarPago(BigDecimal monto) {
        if (estado == Estado.Pagada) {
            throw new IllegalArgumentException("Esta deuda ya está pagada.");
        }
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El pago debe ser mayor que cero.");
        }
        if (monto.compareTo(saldo()) > 0) {
            throw new IllegalArgumentException("El pago supera el saldo de S/ " + saldo().setScale(2) + ".");
        }
    }

    public int getIdDeuda() { return idDeuda; }
    public void setIdDeuda(int idDeuda) { this.idDeuda = idDeuda; }
    public int getIdUsuario() { return idUsuario; }
    public String getAcreedor() { return acreedor; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public BigDecimal getMontoPagado() { return montoPagado; }
    public void setMontoPagado(BigDecimal montoPagado) { this.montoPagado = montoPagado; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
}
