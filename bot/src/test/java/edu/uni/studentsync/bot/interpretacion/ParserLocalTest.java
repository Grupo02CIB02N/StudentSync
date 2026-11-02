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

    @Test
    void dejaALaIALoQueNoTieneFormatoSimple() {
        assertTrue(parser.interpretar("mañana tengo reunión de grupo a las 6", hoy).isEmpty());
        assertTrue(parser.interpretar("gasto almuerzo", hoy).isEmpty());
    }
}
