package edu.uni.studentsync.bot.interpretacion;

import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Origen;
import edu.uni.studentsync.modelo.Recurrencia;
import edu.uni.studentsync.modelo.Tarea;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Conversión de lo que entendió el bot a objetos del modelo (sin BD). */
class ConversorItemsTest {

    private final LocalDate hoy = LocalDate.of(2026, 10, 28);

    private static Interpretacion.Item item(String tipo, String titulo) {
        Interpretacion.Item i = new Interpretacion.Item();
        i.tipo = tipo;
        i.titulo = titulo;
        return i;
    }

    @Test
    void gastoConMontoRedondeadoYOrigenBot() {
        Interpretacion.Item i = item("gasto", "almuerzo");
        i.monto = 12.5;
        Gasto g = assertInstanceOf(Gasto.class, ConversorItems.convertir(i, 1, hoy));
        assertEquals(new BigDecimal("12.50"), g.getMonto());
        assertEquals(hoy, g.getFecha());
        assertEquals(Origen.Bot, g.getOrigen());
    }

    @Test
    void examenSinHoraFinDuraDosHorasYAvisaUnDiaAntes() {
        Interpretacion.Item i = item("examen", "Parcial");
        i.curso = "CB102";
        i.fecha = "2026-11-05";
        i.horaInicio = "8:00";
        Examen e = assertInstanceOf(Examen.class, ConversorItems.convertir(i, 1, hoy));
        assertEquals(LocalDateTime.of(2026, 11, 5, 10, 0), e.getFin());
        assertEquals("CB102", e.getCurso());
        assertEquals(1440, e.getRecordatorioMin());
    }

    @Test
    void claseConRepeticionLunesYMiercoles() {
        Interpretacion.Item i = item("clase", "Cálculo");
        i.fecha = "2026-11-02";
        i.horaInicio = "14:00";
        i.horaFin = "16:00";
        i.repite = "LX";
        assertInstanceOf(Clase.class, ConversorItems.convertir(i, 1, hoy));
        Recurrencia r = ConversorItems.recurrencia(i, LocalDate.of(2026, 11, 2));
        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), r.getDias());
        assertNull(ConversorItems.recurrencia(item("clase", "Sin repetir"), hoy));
    }

    @Test
    void horarioSemanalSinFechaEmpiezaElPrimerDiaMarcadoYGuardaElAula() {
        // así llega una clase leída de la foto del horario: días en rep, sin fecha (hoy es miércoles 28/10)
        Interpretacion.Item i = item("clase", "Seguridad en Redes Industriales I - Teoría");
        i.curso = "CBN03-M";
        i.lugar = "Q4-001A";
        i.horaInicio = "13:00";
        i.horaFin = "15:00";
        i.repite = "LJ";
        Clase c = assertInstanceOf(Clase.class, ConversorItems.convertir(i, 1, hoy));
        assertEquals(LocalDateTime.of(2026, 10, 29, 13, 0), c.getInicio(), "el jueves siguiente");
        assertEquals("Q4-001A", c.getAula());
        assertEquals("CBN03-M", c.getCurso());

        i.fecha = "2026-11-03"; // martes: no es día marcado, empieza el jueves 05/11
        assertEquals(LocalDateTime.of(2026, 11, 5, 13, 0),
                assertInstanceOf(Clase.class, ConversorItems.convertir(i, 1, hoy)).getInicio());
    }

    @Test
    void tareaConFechaVenceAlFinalDelDia() {
        Interpretacion.Item i = item("tarea", "Informe");
        i.fecha = "2026-10-30";
        Tarea t = assertInstanceOf(Tarea.class, ConversorItems.convertir(i, 1, hoy));
        assertEquals(LocalDateTime.of(2026, 10, 30, 23, 59), t.getFechaLimite());
    }

    @Test
    void explicaQueFaltaCuandoElItemEstaIncompleto() {
        assertEquals("falta el monto",
                assertThrows(IllegalArgumentException.class, () -> ConversorItems.convertir(item("gasto", "x"), 1, hoy)).getMessage());
        assertEquals("falta la fecha o la hora de inicio",
                assertThrows(IllegalArgumentException.class, () -> ConversorItems.convertir(item("clase", "x"), 1, hoy)).getMessage());
        Interpretacion.Item fechaMala = item("evento", "Reunión");
        fechaMala.fecha = "5 de noviembre";
        fechaMala.horaInicio = "18:00";
        assertThrows(IllegalArgumentException.class, () -> ConversorItems.convertir(fechaMala, 1, hoy));
    }
}
