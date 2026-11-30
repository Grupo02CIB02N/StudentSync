package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Evento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas unitarias para detección y distribución de cruces de horario en HorariosController. */
class HorariosControllerTest {

    private static final LocalDateTime HOY = LocalDateTime.of(2026, 11, 2, 8, 0);

    private static Actividad crearActividad(String titulo, int horaInicio, int horaFin) {
        return new Evento(1, titulo, HOY.withHour(horaInicio), HOY.withHour(horaFin), null);
    }

    @Test
    void seCruzanDetectaSuperposicionCorrectamente() {
        Actividad a1 = crearActividad("Física I", 8, 10);
        Actividad a2 = crearActividad("Química General", 9, 11);
        Actividad a3 = crearActividad("Cálculo I", 10, 12);
        Actividad a4 = crearActividad("Programación", 14, 16);

        // a1 (8-10) y a2 (9-11) se cruzan
        assertTrue(HorariosController.seCruzan(a1, a2));
        assertTrue(HorariosController.seCruzan(a2, a1));

        // a1 (8-10) y a3 (10-12) son contiguos: no hay cruce
        assertFalse(HorariosController.seCruzan(a1, a3));
        assertFalse(HorariosController.seCruzan(a3, a1));

        // a1 (8-10) y a4 (14-16) están separados: no hay cruce
        assertFalse(HorariosController.seCruzan(a1, a4));
    }

    @Test
    void tieneCruceIdentificaActividadesEnConflicto() {
        Actividad a1 = crearActividad("Clase A", 8, 10);
        Actividad a2 = crearActividad("Clase B", 9, 11);
        Actividad libre = crearActividad("Clase Sin Cruce", 14, 16);

        List<Actividad> delDia = List.of(a1, a2, libre);

        assertTrue(HorariosController.tieneCruce(a1, delDia));
        assertTrue(HorariosController.tieneCruce(a2, delDia));
        assertFalse(HorariosController.tieneCruce(libre, delDia));
    }

    @Test
    void asignarCarrilesDivideEnIzquierdoYDerecho() {
        Actividad a1 = crearActividad("Clase 1", 8, 10);
        Actividad a2 = crearActividad("Clase 2", 8, 10); // mismo horario exacto
        Actividad a3 = crearActividad("Clase 3", 14, 16); // sin cruce

        List<Integer> carriles = HorariosController.asignarCarriles(List.of(a1, a2, a3));

        assertEquals(0, carriles.get(0)); // Carril 0 (Izquierda)
        assertEquals(1, carriles.get(1)); // Carril 1 (Derecha)
        assertEquals(0, carriles.get(2)); // Carril 0 (Vuelve a empezar al no haber cruce)
    }

    @Test
    void dosCrucesSeDividenEnDosYTresCrucesNoSeTapan() {
        Actividad a1 = crearActividad("Clase 1", 8, 10);
        Actividad a2 = crearActividad("Clase 2", 9, 11);
        List<Actividad> dos = List.of(a1, a2);
        List<Integer> carrilesDos = HorariosController.asignarCarriles(dos);
        assertEquals(2, HorariosController.carrilesDelCruce(0, dos, carrilesDos));
        assertEquals(2, HorariosController.carrilesDelCruce(1, dos, carrilesDos));

        // tres a la misma hora: cada una en su propio carril (con % 2 dos quedaban una encima de otra)
        List<Actividad> tres = List.of(a1, crearActividad("Clase 2", 8, 10), crearActividad("Clase 3", 8, 10));
        List<Integer> carrilesTres = HorariosController.asignarCarriles(tres);
        assertEquals(List.of(0, 1, 2), carrilesTres);
        for (int i = 0; i < 3; i++) {
            assertEquals(3, HorariosController.carrilesDelCruce(i, tres, carrilesTres));
        }
    }

    @Test
    void lunesDeDevuelveElLunesDeLaSemanaDeCualquierFecha() {
        assertEquals(LocalDate.of(2026, 11, 30), HorariosController.lunesDe(LocalDate.of(2026, 11, 30)));
        assertEquals(LocalDate.of(2026, 11, 30), HorariosController.lunesDe(LocalDate.of(2026, 12, 3)));
        assertEquals(LocalDate.of(2026, 11, 30), HorariosController.lunesDe(LocalDate.of(2026, 12, 6)));
    }

    @Test
    void horaEnPosicionRedondeaAMediaHoraYRespetaLimites() {
        assertEquals(LocalTime.of(6, 0), HorariosController.horaEnPosicion(-10));
        assertEquals(LocalTime.of(8, 0), HorariosController.horaEnPosicion(88));
        assertEquals(LocalTime.of(8, 30), HorariosController.horaEnPosicion(110));
        assertEquals(LocalTime.of(23, 0), HorariosController.horaEnPosicion(5000));
    }
}
