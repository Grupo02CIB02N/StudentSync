package edu.uni.studentsync.desktop.controlador;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Pruebas unitarias de validación del formulario de movimientos (T6, HU-06). */
class MovimientoFormControllerTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 30);

    @Test
    void aceptaValoresValidosConComaOPuntoYDescripcionOpcional() {
        assertNull(MovimientoFormController.validar("12.50", HOY, HOY, "Almuerzo"));
        assertNull(MovimientoFormController.validar("12,5", HOY.minusDays(1), HOY, null));
        assertNull(MovimientoFormController.validar("S/ 100", HOY, HOY, "   "));
        assertNull(MovimientoFormController.validar("1", HOY, HOY, "a".repeat(MovimientoFormController.MAX_DESCRIPCION)));
    }

    @Test
    void rechazaMontoInvalidoODecimalesDeMas() {
        assertEquals("El monto es obligatorio.", MovimientoFormController.validar("  ", HOY, HOY, "Café"));
        assertNotNull(MovimientoFormController.validar("0", HOY, HOY, "Café"));
        assertNotNull(MovimientoFormController.validar("-10", HOY, HOY, "Café"));
        assertNotNull(MovimientoFormController.validar("12.345", HOY, HOY, "Café"));
        assertNotNull(MovimientoFormController.validar("abc", HOY, HOY, "Café"));
    }

    @Test
    void rechazaFechaNulaOFuturaYDescripcionMuyLarga() {
        assertEquals("Elija la fecha.", MovimientoFormController.validar("15.00", null, HOY, "Pasaje"));
        assertEquals("La fecha no puede ser posterior a hoy.",
                MovimientoFormController.validar("15.00", HOY.plusDays(1), HOY, "Pasaje"));
        assertNotNull(MovimientoFormController.validar("15.00", HOY, HOY,
                "x".repeat(MovimientoFormController.MAX_DESCRIPCION + 1)));
    }
}
