package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.modelo.Tarea;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Pruebas unitarias de apoyo para edición y conteo en TareasController (HU-05). */
class TareasControllerTest {

    @Test
    void fechaAlEditarConservaHoraPreviaOUsaFinDelDia() {
        LocalDate nuevaFecha = LocalDate.of(2026, 12, 10);
        LocalDateTime previaConHora = LocalDateTime.of(2026, 12, 1, 14, 30);

        assertEquals(LocalDateTime.of(2026, 12, 10, 14, 30),
                TareasController.fechaAlEditar(nuevaFecha, previaConHora));
        assertEquals(LocalDateTime.of(2026, 12, 10, 23, 59),
                TareasController.fechaAlEditar(nuevaFecha, null));
        assertNull(TareasController.fechaAlEditar(null, previaConHora));
    }

    @Test
    void contarPendientesExcluyeLasCompletadas() {
        Tarea pendiente = new Tarea(1, "Hacer informe", null);
        Tarea completada = new Tarea(1, "Enviar correo", null);
        completada.setCompletada(true);

        assertEquals(1, TareasController.contarPendientes(List.of(pendiente, completada)));
        assertEquals(0, TareasController.contarPendientes(List.of(completada)));
    }
}
