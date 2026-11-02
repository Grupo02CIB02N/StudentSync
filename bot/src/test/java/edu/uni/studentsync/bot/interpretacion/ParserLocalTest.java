package edu.uni.studentsync.bot.interpretacion;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** El parser local resuelve los mensajes simples sin gastar tokens (RNF-05). */
class ParserLocalTest {

    private final ParserLocal parser = new ParserLocal();
    private final LocalDate hoy = LocalDate.of(2026, 10, 28);

    @Test
    void reconoceGastoConDecimales() {
        Interpretacion.Item item = parser.interpretar("gasto 12.50 almuerzo", hoy).orElseThrow().items.get(0);
        assertEquals("gasto", item.tipo);
        assertEquals(12.50, item.monto);
        assertEquals("almuerzo", item.titulo);
        assertEquals("2026-10-28", item.fecha);
    }

    @Test
    void reconoceFormasCortasYComaDecimal() {
        assertEquals("ingreso", parser.interpretar("i 200 propina", hoy).orElseThrow().items.get(0).tipo);
        assertEquals(8.5, parser.interpretar("g s/ 8,5 pasaje", hoy).orElseThrow().items.get(0).monto);
        assertEquals("pasaje", parser.interpretar("gasté 3 en pasaje", hoy).orElseThrow().items.get(0).titulo);
    }

    @Test
    void reconoceTarea() {
        Interpretacion.Item item = parser.interpretar("tarea: leer capítulo 3", hoy).orElseThrow().items.get(0);
        assertEquals("tarea", item.tipo);
        assertEquals("leer capítulo 3", item.titulo);
    }

    // hoy = miércoles 2026-10-28

    @Test
    void gastoConAyerHoyYAnteayer() {
        Interpretacion.Item ayer = parser.interpretar("gasto 10 almuerzo ayer", hoy).orElseThrow().items.get(0);
        assertEquals("almuerzo", ayer.titulo);
        assertEquals("2026-10-27", ayer.fecha);
        assertEquals("2026-10-26", parser.interpretar("ingreso 50 propina anteayer", hoy).orElseThrow().items.get(0).fecha);
        assertEquals("2026-10-28", parser.interpretar("g 3 pan hoy", hoy).orElseThrow().items.get(0).fecha);
    }

    @Test
    void gastoConDiaDeLaSemanaEsElDiaPasado() {
        Interpretacion.Item item = parser.interpretar("gasto 15 taxi el lunes", hoy).orElseThrow().items.get(0);
        assertEquals("taxi", item.titulo);
        assertEquals("2026-10-26", item.fecha);
    }

    @Test
    void tareaConMananaYPasadoManana() {
        Interpretacion.Item item = parser.interpretar("tarea leer cap 3 para mañana", hoy).orElseThrow().items.get(0);
        assertEquals("leer cap 3", item.titulo);
        assertEquals("2026-10-29", item.fecha);
        assertEquals("2026-10-30", parser.interpretar("t informe pasado manana", hoy).orElseThrow().items.get(0).fecha);
    }

    @Test
    void tareaConDiaDeLaSemanaEsElProximo() {
        assertEquals("2026-10-30", parser.interpretar("tarea informe para el viernes", hoy).orElseThrow().items.get(0).fecha);
        assertEquals("2026-11-04", parser.interpretar("tarea exponer el miércoles", hoy).orElseThrow().items.get(0).fecha);
    }

    @Test
    void tareaConFechaDiaMes() {
        Interpretacion.Item item = parser.interpretar("tarea entregar monografía para el 15/11", hoy).orElseThrow().items.get(0);
        assertEquals("entregar monografía", item.titulo);
        assertEquals("2026-11-15", item.fecha);
    }

    @Test
    void sinFechaOConFechaImposibleNoCambiaElTexto() {
        Interpretacion.Item sinFecha = parser.interpretar("tarea leer capítulo 3", hoy).orElseThrow().items.get(0);
        assertEquals(null, sinFecha.fecha);
        Interpretacion.Item imposible = parser.interpretar("tarea algo para el 31/02", hoy).orElseThrow().items.get(0);
        assertEquals("algo para el 31/02", imposible.titulo);
        assertEquals("mañana", parser.interpretar("tarea mañana", hoy).orElseThrow().items.get(0).titulo);
    }

    @Test
    void dejaALaIALoQueNoTieneFormatoSimple() {
        assertTrue(parser.interpretar("mañana tengo reunión de grupo a las 6", hoy).isEmpty());
        assertTrue(parser.interpretar("gasto almuerzo", hoy).isEmpty());
    }
}
