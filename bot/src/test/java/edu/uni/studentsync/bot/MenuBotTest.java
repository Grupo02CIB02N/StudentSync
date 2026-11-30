package edu.uni.studentsync.bot;

import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Tarea;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menú y respuestas instantáneas del bot (sin BD ni Telegram). */
class MenuBotTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 2, 9, 0);

    @Test
    void reconoceLosComandosConArrobaYConEnie() {
        assertEquals("/manana", MenuBot.comando("/mañana"));
        assertEquals("/hoy", MenuBot.comando("/hoy@StudentSyncBot"));
        assertEquals("/menu", MenuBot.comando("  /MENU  "));
        assertEquals("gasto", MenuBot.comando("gasto 12 almuerzo"));
        assertEquals("", MenuBot.comando(""));
    }

    @Test
    void elMenuSeparaLoInstantaneoDeLoQueUsaIAYMuestraLaCuota() {
        String menu = MenuBot.menu(5, 30, 60);
        assertTrue(menu.indexOf("Al instante") < menu.indexOf("Con IA"));
        assertTrue(menu.contains("te quedan 25 de 30 hoy"));
        assertTrue(!MenuBot.menu(-1, 30, 60).contains("te quedan"), "sin cuenta vinculada no hay cuota");
    }

    @Test
    void agendaTareasYSaldoEnTextoClaro() {
        Clase clase = new Clase(1, "Cálculo", AHORA.withHour(14), AHORA.withHour(16), null, null);
        Examen examen = new Examen(1, "Parcial", "CB102", AHORA.withHour(8), AHORA.withHour(10));
        assertEquals("📅 Hoy:\n• 08:00–10:00 Examen · Parcial\n• 14:00–16:00 Clase · Cálculo",
                MenuBot.agenda("Hoy", List.of(examen, clase)));
        assertEquals("Mañana no tienes actividades. 🎉", MenuBot.agenda("Mañana", List.of()));

        Tarea vencida = new Tarea(1, "Informe", AHORA.minusDays(1).withHour(23).withMinute(59));
        assertEquals("📝 Tareas pendientes:\n• Informe — 01/11 23:59 (vencida)\n• Leer cap. 3",
                MenuBot.tareas(List.of(vencida, new Tarea(1, "Leer cap. 3", null)), AHORA));
        assertEquals("💰 Balance de noviembre: S/ -12.50 (gastaste más de lo que ingresó)",
                MenuBot.saldo(new BigDecimal("-12.50"), YearMonth.of(2026, 11)));
    }

    @Test
    void semanaAgrupaPorDiaYFiguraEnMenuYComandos() {
        assertTrue(MenuBot.COMANDOS.stream().anyMatch(c -> "semana".equals(c[0])));
        assertTrue(MenuBot.menu(0, 30, 60).contains("/semana"));
        assertEquals("No tienes actividades en los próximos 7 días. 🎉",
                MenuBot.agendaSemana(AHORA.toLocalDate(), List.of()));

        Examen hoy = new Examen(1, "Parcial", "CB102", AHORA.withHour(8), AHORA.withHour(10));
        Clase pasadoManana = new Clase(1, "Física", AHORA.plusDays(2).withHour(14), AHORA.plusDays(2).withHour(16), null, null);
        String respuesta = MenuBot.agendaSemana(AHORA.toLocalDate(), List.of(hoy, pasadoManana));
        assertTrue(respuesta.startsWith("📅 Próximos 7 días:"));
        assertTrue(respuesta.contains("Hoy ("));
        assertTrue(respuesta.contains("• 08:00–10:00 Examen · Parcial"));
        assertTrue(respuesta.contains("• 14:00–16:00 Clase · Física"));
        assertTrue(respuesta.indexOf("Examen · Parcial") < respuesta.indexOf("Clase · Física"));
    }
}
