package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Compromiso que se repite cada mes: pasaje, pensión, suscripción (tabla GastoFijo). */
public class GastoFijo {

    private int idGastoFijo;
    private final int idUsuario;
    private final String descripcion;
    private final BigDecimal monto;
    private final int diaPago;
    private Integer idCategoria;

    public GastoFijo(int idUsuario, String descripcion, BigDecimal monto, int diaPago) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (diaPago < 1 || diaPago > 31) {
            throw new IllegalArgumentException("El día de pago debe estar entre 1 y 31.");
        }
        this.idUsuario = idUsuario;
        this.descripcion = descripcion.trim();
        this.monto = monto;
        this.diaPago = diaPago;
    }

    /** Fecha de pago en el mes indicado (el día 31 en un mes de 30 días se paga el último día). */
    public LocalDate fechaDePago(YearMonth mes) {
        return mes.atDay(Math.min(diaPago, mes.lengthOfMonth()));
    }

    public int getIdGastoFijo() { return idGastoFijo; }
    public void setIdGastoFijo(int idGastoFijo) { this.idGastoFijo = idGastoFijo; }
    public int getIdUsuario() { return idUsuario; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getMonto() { return monto; }
    public int getDiaPago() { return diaPago; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
}
