package edu.uni.studentsync.desktop.controlador;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Lectura de los campos de texto del formulario de actividad (no abre la ventana). */
class ActividadFormControllerTest {

    @Test
    void leeHorasEnLosFormatosHabituales() {
        assertEquals(LocalTime.of(8, 0), ActividadFormController.leerHora("8", "de inicio"));
        assertEquals(LocalTime.of(8, 30), ActividadFormController.leerHora(" 08:30 ", "de inicio"));
        assertEquals(LocalTime.of(23, 59), ActividadFormController.leerHora("23:59", "de fin"));
    }

    @Test
    void rechazaHorasInvalidasConUnMensajeClaro() {
        assertEquals("Escriba la hora de inicio como 08:00.",
                assertThrows(IllegalArgumentException.class, () -> ActividadFormController.leerHora("8am", "de inicio")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> ActividadFormController.leerHora("24:00", "de fin"));
        assertThrows(IllegalArgumentException.class, () -> ActividadFormController.leerHora("10:75", "de fin"));
        assertThrows(IllegalArgumentException.class, () -> ActividadFormController.leerHora("", "de fin"));
    }

    @Test
    void elPesoEsOpcionalYVaDe1A100() {
        assertNull(ActividadFormController.leerPeso(" "));
        assertEquals(30, ActividadFormController.leerPeso("30%"));
        assertThrows(IllegalArgumentException.class, () -> ActividadFormController.leerPeso("0"));
        assertThrows(IllegalArgumentException.class, () -> ActividadFormController.leerPeso("treinta"));
    }

    @Test
    void elFinPropuestoEsUnaHoraDespuesSinPasarDeLaMedianoche() {
        assertEquals(LocalTime.of(9, 0), ActividadFormController.finPorDefecto(LocalTime.of(8, 0)));
        assertEquals(LocalTime.of(9, 30), ActividadFormController.finPorDefecto(LocalTime.of(8, 30)));
        assertEquals(LocalTime.of(23, 59), ActividadFormController.finPorDefecto(LocalTime.of(23, 30)));
    }
}
