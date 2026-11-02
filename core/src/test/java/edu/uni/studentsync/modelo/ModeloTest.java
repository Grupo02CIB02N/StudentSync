package edu.uni.studentsync.modelo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Reglas de negocio del modelo: CP-02 (fin ≤ inicio) y CP-04 (monto ≤ 0). */
class ModeloTest {

    @Test
    void rechazaActividadConFinAntesDelInicio() {
        LocalDateTime inicio = LocalDateTime.of(2026, 11, 5, 10, 0);
        assertThrows(IllegalArgumentException.class,
                () -> new Examen(1, "Parcial", "Cálculo", inicio, inicio.minusHours(1)));
    }

    @Test
    void elColorDeLaActividadDebeSerRRGGBB() {
        LocalDateTime inicio = LocalDateTime.of(2026, 11, 5, 10, 0);
        Examen e = new Examen(1, "Parcial", "Cálculo", inicio, inicio.plusHours(2));
        e.setColor("#2e9e6b");
        assertEquals("#2E9E6B", e.getColor());
        assertThrows(IllegalArgumentException.class, () -> e.setColor("verde"));
        assertThrows(IllegalArgumentException.class, () -> e.setColor("#12345"));
        e.setColor(null);
        assertNull(e.getColor());
    }

    @Test
    void rechazaMovimientoConMontoCeroONegativo() {
        LocalDate hoy = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> new Gasto(1, BigDecimal.ZERO, hoy, "x", null));
        assertThrows(IllegalArgumentException.class, () -> new Ingreso(1, new BigDecimal("-5"), hoy, "x"));
    }

    @Test
    void leerMontoAceptaFormatosComunesYRechazaLosInvalidos() {
        assertEquals(new BigDecimal("12.50"), Movimiento.leerMonto("12,5"));
        assertEquals(new BigDecimal("15.00"), Movimiento.leerMonto("S/ 15"));
        assertEquals(new BigDecimal("0.30"), Movimiento.leerMonto(" .3 "));
        assertThrows(IllegalArgumentException.class, () -> Movimiento.leerMonto("doce"));
        assertThrows(IllegalArgumentException.class, () -> Movimiento.leerMonto("0"));
        assertThrows(IllegalArgumentException.class, () -> Movimiento.leerMonto("-5"));
        assertThrows(IllegalArgumentException.class, () -> Movimiento.leerMonto("1.555"));
        assertThrows(IllegalArgumentException.class, () -> Movimiento.leerMonto("100000000"));
        assertThrows(IllegalArgumentException.class, () -> Movimiento.leerMonto(null));
    }

    @Test
    void gastoRestaEIngresoSumaEnElBalance() {
        LocalDate hoy = LocalDate.now();
        assertEquals(new BigDecimal("-15.50"), new Gasto(1, new BigDecimal("15.50"), hoy, "Almuerzo", "Efectivo").efectoEnBalance());
        assertEquals(new BigDecimal("200"), new Ingreso(1, new BigDecimal("200"), hoy, "Propina").efectoEnBalance());
    }
}
