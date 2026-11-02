package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dinero que sale (comida, transporte, materiales...). */
public class Gasto extends Movimiento {

    private String metodoPago;

    public Gasto(int idUsuario, BigDecimal monto, LocalDate fecha, String descripcion, String metodoPago) {
        super(idUsuario, monto, fecha, descripcion);
        this.metodoPago = metodoPago;
    }

    @Override
    public String getTipo() { return "Gasto"; }

    @Override
    public BigDecimal efectoEnBalance() { return getMonto().negate(); }

    public String getMetodoPago() { return metodoPago; }
}
