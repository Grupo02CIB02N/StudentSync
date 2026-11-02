package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.CapturaBot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Validación del estado final en CapturaBotDAO.resolver (no necesita SQL Server). */
class CapturaBotDAOValidacionTest {

    @Test
    void aceptaSoloLosEstadosFinales() {
        assertEquals(CapturaBot.Estado.Confirmada, CapturaBotDAO.estadoFinal("Confirmada"));
        assertEquals(CapturaBot.Estado.Corregida, CapturaBotDAO.estadoFinal("Corregida"));
        assertThrows(IllegalArgumentException.class, () -> CapturaBotDAO.estadoFinal("Pendiente"));
        assertThrows(IllegalArgumentException.class, () -> CapturaBotDAO.estadoFinal("confirmada"));
        assertThrows(IllegalArgumentException.class, () -> CapturaBotDAO.estadoFinal(null));
    }
}
