package edu.uni.studentsync.modelo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void rechazaMovimientoConMontoCeroONegativo() {
        LocalDate hoy = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> new Gasto(1, BigDecimal.ZERO, hoy, "x", null));
        assertThrows(IllegalArgumentException.class, () -> new Ingreso(1, new BigDecimal("-5"), hoy, "x"));
    }

    @Test
    void gastoRestaEIngresoSumaEnElBalance() {
        LocalDate hoy = LocalDate.now();
        assertEquals(new BigDecimal("-15.50"), new Gasto(1, new BigDecimal("15.50"), hoy, "Almuerzo", "Efectivo").efectoEnBalance());
        assertEquals(new BigDecimal("200"), new Ingreso(1, new BigDecimal("200"), hoy, "Propina").efectoEnBalance());
    }
}
