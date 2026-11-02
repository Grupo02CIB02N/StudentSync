package edu.uni.studentsync.modelo;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Expansión de actividades recurrentes (HU-04). */
class RecurrenciaTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 2);

    @Test
    void lunesYMiercolesPorOchoSemanasSonDieciseisFechas() {
        Recurrencia r = Recurrencia.semanal(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), LUNES.plusWeeks(8).minusDays(1));
        assertEquals(5, r.getDiasSemana(), "Lun=1 + Mié=4");

        List<LocalDate> fechas = r.fechasEntre(LUNES, LUNES, LUNES.plusYears(1));

        assertEquals(16, fechas.size());
        assertEquals(LUNES, fechas.get(0));
        assertEquals(LUNES.plusDays(2), fechas.get(1));
        assertTrue(fechas.stream().allMatch(d -> d.getDayOfWeek() == DayOfWeek.MONDAY || d.getDayOfWeek() == DayOfWeek.WEDNESDAY));
    }

    @Test
    void soloDevuelveLasFechasDelRangoPedido() {
        Recurrencia r = Recurrencia.semanal(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), null);
        LocalDate terceraSemana = LUNES.plusWeeks(2);
        assertEquals(List.of(terceraSemana, terceraSemana.plusDays(2)), r.fechasEntre(LUNES, terceraSemana, terceraSemana.plusDays(6)));
    }

    @Test
    void diariaCadaDosDiasYMensual() {
        Recurrencia diaria = new Recurrencia(Recurrencia.Frecuencia.Diaria, 2, null, null);
        assertEquals(List.of(LUNES, LUNES.plusDays(2), LUNES.plusDays(4), LUNES.plusDays(6)),
                diaria.fechasEntre(LUNES, LUNES, LUNES.plusDays(6)));
        Recurrencia mensual = new Recurrencia(Recurrencia.Frecuencia.Mensual, 1, null, null);
        assertEquals(List.of(LUNES, LUNES.plusMonths(1), LUNES.plusMonths(2)), mensual.fechasEntre(LUNES, LUNES, LUNES.plusMonths(2)));
    }

    @Test
    void semanalSinDiasNoEsValida() {
        assertThrows(IllegalArgumentException.class, () -> Recurrencia.semanal(Set.of(), null));
    }

    @Test
    void laOcurrenciaConservaLaSubclaseLaHoraYLosDatos() {
        Clase clase = new Clase(1, "Software", LUNES.atTime(8, 0), LUNES.atTime(10, 0), "R1-201", null);
        clase.setCurso("CIB02");
        clase.setIdActividad(7);

        Clase copia = assertInstanceOf(Clase.class, clase.ocurrenciaEn(LUNES.plusDays(2)));

        assertEquals(LocalDateTime.of(2026, 11, 4, 8, 0), copia.getInicio());
        assertEquals(LocalDateTime.of(2026, 11, 4, 10, 0), copia.getFin());
        assertEquals("CIB02", copia.getCurso());
        assertEquals(7, copia.getIdActividad());
    }
}
