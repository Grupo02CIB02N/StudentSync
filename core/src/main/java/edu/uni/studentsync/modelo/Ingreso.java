package edu.uni.studentsync.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dinero que recibe el estudiante (propina, sueldo, beca...). */
public class Ingreso extends Movimiento {

    public Ingreso(int idUsuario, BigDecimal monto, LocalDate fecha, String descripcion) {
        super(idUsuario, monto, fecha, descripcion);
    }

    @Override
    public String getTipo() { return "Ingreso"; }

    @Override
    public BigDecimal efectoEnBalance() { return getMonto(); }
}
