package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

/** Límite de gasto mensual en una categoría (tabla Presupuesto), con lo gastado al consultarlo. */
public class Presupuesto {

    private int idPresupuesto;
    private final int idUsuario;
    private final int idCategoria;
    private final YearMonth mes;
    private final BigDecimal montoLimite;
    private String nombreCategoria;
    private BigDecimal gastado = BigDecimal.ZERO;

    public Presupuesto(int idUsuario, int idCategoria, YearMonth mes, BigDecimal montoLimite) {
        if (mes == null || mes.getYear() < 2024 || mes.getYear() > 2100) {
            throw new IllegalArgumentException("El mes del presupuesto no es válido.");
        }
        if (montoLimite == null || montoLimite.signum() <= 0) {
            throw new IllegalArgumentException("El límite debe ser mayor que cero.");
        }
        this.idUsuario = idUsuario;
        this.idCategoria = idCategoria;
        this.mes = mes;
        this.montoLimite = montoLimite;
    }

    /** Indica si lo gastado ya pasó el límite. */
    public boolean estaExcedido() { return gastado.compareTo(montoLimite) > 0; }

    /** Porcentaje usado del límite (puede pasar de 100). */
    public int porcentajeUsado() {
        return gastado.multiply(BigDecimal.valueOf(100)).divide(montoLimite, 0, RoundingMode.HALF_UP).intValue();
    }

    public int getIdPresupuesto() { return idPresupuesto; }
    public void setIdPresupuesto(int idPresupuesto) { this.idPresupuesto = idPresupuesto; }
    public int getIdUsuario() { return idUsuario; }
    public int getIdCategoria() { return idCategoria; }
    public YearMonth getMes() { return mes; }
    public BigDecimal getMontoLimite() { return montoLimite; }
    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }
    public BigDecimal getGastado() { return gastado; }
    public void setGastado(BigDecimal gastado) { this.gastado = gastado; }
}
