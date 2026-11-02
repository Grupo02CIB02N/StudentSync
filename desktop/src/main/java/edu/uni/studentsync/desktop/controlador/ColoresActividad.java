package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Examen;
import javafx.scene.paint.Color;

import java.util.Locale;

/**
 * Color de cada actividad en Horarios: el que eligió el usuario o, si no eligió, uno automático
 * de una paleta según el curso (todas las sesiones de un mismo curso comparten color).
 */
final class ColoresActividad {

    /** Colores con buen contraste para texto blanco, en modo claro y oscuro. */
    static final String[] PALETA = {"#4A6FA5", "#2E9E6B", "#7B61FF", "#D9822B", "#C2185B",
            "#00838F", "#6D4C41", "#5C6BC0", "#AF4448", "#558B2F"};

    private ColoresActividad() { }

    /** Color que se pinta para la actividad (#RRGGBB). */
    static String colorDe(Actividad a) {
        return a.getColor() != null ? a.getColor() : automatico(a);
    }

    /** Color de la paleta según el código del curso o, si no tiene, el título. */
    static String automatico(Actividad a) {
        String curso = a instanceof Clase c ? c.getCurso() : a instanceof Examen e ? e.getCurso() : null;
        String clave = (curso == null || curso.isBlank() ? a.getTitulo() : curso).trim().toLowerCase(Locale.ROOT);
        return PALETA[Math.floorMod(clave.hashCode(), PALETA.length)];
    }

    /** Indica si el fondo es claro y necesita texto oscuro para leerse (luminancia relativa, WCAG). */
    static boolean esClaro(String hex) {
        Color c = Color.web(hex);
        double luminancia = 0.2126 * lineal(c.getRed()) + 0.7152 * lineal(c.getGreen()) + 0.0722 * lineal(c.getBlue());
        return luminancia > 0.4;
    }

    /** Color de JavaFX a #RRGGBB (para guardar lo elegido en el ColorPicker). */
    static String aHex(Color c) {
        return String.format("#%02X%02X%02X",
                Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }

    private static double lineal(double canal) {
        return canal <= 0.03928 ? canal / 12.92 : Math.pow((canal + 0.055) / 1.055, 2.4);
    }
}
