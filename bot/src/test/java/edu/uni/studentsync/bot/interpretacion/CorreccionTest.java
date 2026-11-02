package edu.uni.studentsync.bot.interpretacion;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Correcciones resueltas sin IA (0 tokens). */
class CorreccionTest {

    private final LocalDate hoy = LocalDate.of(2026, 10, 28); // miércoles

    private static Interpretacion dosItems() {
        Interpretacion i = new Interpretacion();
        for (String titulo : new String[]{"Parcial", "Práctica"}) {
            Interpretacion.Item item = new Interpretacion.Item();
            item.tipo = "examen";
            item.titulo = titulo;
            item.fecha = "2026-11-05";
            item.horaInicio = "08:00";
            i.items.add(item);
        }
        return i;
    }

    @Test
    void corrigeHoraYFinDelPrimerItemPorDefecto() {
        Interpretacion i = dosItems();
        assertTrue(Correccion.aplicar(i, "corrige: hora 9", hoy));
        assertTrue(Correccion.aplicar(i, "corrige fin 10:30", hoy));
        assertEquals("09:00", i.items.get(0).horaInicio);
        assertEquals("10:30", i.items.get(0).horaFin);
        assertEquals("08:00", i.items.get(1).horaInicio);
    }

    @Test
    void corrigeElItemIndicadoConFechaRelativaOTitulo() {
        Interpretacion i = dosItems();
        assertTrue(Correccion.aplicar(i, "corrige 2 fecha el viernes", hoy));
        assertTrue(Correccion.aplicar(i, "Corrige 2 título: Práctica Calificada 3", hoy));
        assertEquals("2026-10-30", i.items.get(1).fecha);
        assertEquals("Práctica Calificada 3", i.items.get(1).titulo);
    }

    @Test
    void corrigeMonto() {
        Interpretacion i = new Interpretacion();
        Interpretacion.Item gasto = new Interpretacion.Item();
        gasto.tipo = "gasto";
        gasto.monto = 12.0;
        i.items.add(gasto);
        assertTrue(Correccion.aplicar(i, "corrige monto S/ 15,50", hoy));
        assertEquals(15.5, gasto.monto);
    }

    @Test
    void loQueNoEntiendeSeLoDejaALaIA() {
        Interpretacion i = dosItems();
        assertFalse(Correccion.aplicar(i, "corrige: era en la tarde, no en la mañana", hoy));
        assertFalse(Correccion.aplicar(i, "corrige hora 25:00", hoy));
        assertFalse(Correccion.aplicar(i, "corrige 3 hora 10:00", hoy), "no hay ítem 3");
        assertFalse(Correccion.aplicar(i, "corrige monto cero", hoy));
    }

    @Test
    void ordenaLasHorasCruzadasSinIA() {
        // caso real (02/11): la IA devolvió 15:00–13:00 y el usuario escribió "solo corregir los ordenes"
        Interpretacion i = dosItems();
        i.items.get(0).horaInicio = "15:00";
        i.items.get(0).horaFin = "13:00";
        i.items.get(1).horaFin = "10:00";
        assertTrue(Correccion.aplicar(i, "solo corregir los ordenes, en todos los casos estan invertidos", hoy));
        assertEquals("13:00", i.items.get(0).horaInicio);
        assertEquals("15:00", i.items.get(0).horaFin);
        assertEquals("08:00", i.items.get(1).horaInicio, "el que ya estaba bien no cambia");
        assertTrue(Correccion.aplicar(i, "corrige: invierte las horas", hoy));
        assertEquals("13:00", i.items.get(0).horaInicio, "pedirlo dos veces no las vuelve a cruzar");
    }
}
