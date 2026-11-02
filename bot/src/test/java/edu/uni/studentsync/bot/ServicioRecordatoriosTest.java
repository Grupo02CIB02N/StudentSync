package edu.uni.studentsync.bot;

import edu.uni.studentsync.bot.telegram.TelegramApi;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Examen;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Recordatorios: un solo aviso por ocurrencia y texto claro (HU-12, sin BD ni Telegram). */
class ServicioRecordatoriosTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 5, 7, 30);

    private static Examen parcial(LocalDateTime inicio) {
        Examen e = new Examen(1, "Parcial", "CB102", inicio, inicio.plusHours(2));
        e.setIdActividad(42);
        e.setRecordatorioMin(30);
        return e;
    }

    @Test
    void unaOcurrenciaSeAvisaUnaSolaVez() {
        ServicioRecordatorios servicio = new ServicioRecordatorios(new TelegramApi("token-de-prueba"));
        Actividad examen = parcial(AHORA.plusMinutes(30));

        assertEquals(1, servicio.nuevas(List.of(examen), AHORA).size());
        assertTrue(servicio.nuevas(List.of(examen), AHORA.plusMinutes(1)).isEmpty(), "ya se avisó");
        assertEquals(1, servicio.nuevas(List.of(parcial(AHORA.plusWeeks(1).plusMinutes(30))), AHORA.plusWeeks(1)).size(),
                "la ocurrencia de la semana siguiente es otra");
    }

    @Test
    void elMensajeDiceCuantoFaltaYCuando() {
        assertEquals("⏰ En 30 min: Examen · Parcial (08:00–10:00 · hoy)", ServicioRecordatorios.mensaje(parcial(AHORA.plusMinutes(30)), AHORA));
        assertEquals("⏰ En 1 día(s): Examen · Parcial (07:30–09:30 · mañana)",
                ServicioRecordatorios.mensaje(parcial(AHORA.plusDays(1)), AHORA));
        assertEquals("⏰ En 2 h: Examen · Parcial (09:30–11:30 · hoy)", ServicioRecordatorios.mensaje(parcial(AHORA.plusHours(2)), AHORA));
    }
}
