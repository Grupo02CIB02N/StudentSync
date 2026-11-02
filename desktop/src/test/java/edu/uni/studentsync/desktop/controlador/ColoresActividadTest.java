package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Evento;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Colores de Horarios: propio, automático por curso y contraste del texto (sin pantalla ni BD). */
class ColoresActividadTest {

    private static final LocalDateTime LUNES = LocalDateTime.of(2026, 11, 2, 13, 0);

    private static Clase clase(String titulo, String curso) {
        Clase c = new Clase(1, titulo, LUNES, LUNES.plusHours(2), null, null);
        c.setCurso(curso);
        return c;
    }

    @Test
    void laTeoriaYElLaboratorioDeUnCursoCompartenColorAutomatico() {
        String teoria = ColoresActividad.colorDe(clase("Seguridad en Redes - Teoría", "CBN03-M"));
        assertEquals(teoria, ColoresActividad.colorDe(clase("Seguridad en Redes - Laboratorio", "cbn03-m ")));
        Evento sinCurso = new Evento(1, "Natación", LUNES, LUNES.plusHours(1), null);
        assertTrue(List.of(ColoresActividad.PALETA).contains(ColoresActividad.colorDe(sinCurso)));
    }

    @Test
    void elColorElegidoGanaAlAutomatico() {
        Clase c = clase("Cálculo", "CB102");
        c.setColor("#FFEB3B");
        assertEquals("#FFEB3B", ColoresActividad.colorDe(c));
    }

    @Test
    void sobreColoresClarosElTextoVaOscuro() {
        assertTrue(ColoresActividad.esClaro("#FFEB3B"), "amarillo");
        assertTrue(ColoresActividad.esClaro("#FFFFFF"));
        for (String color : ColoresActividad.PALETA) {
            assertFalse(ColoresActividad.esClaro(color), color + " de la paleta lleva texto blanco");
        }
        assertEquals("#4A6FA5", ColoresActividad.aHex(Color.web("#4a6fa5")));
    }
}
