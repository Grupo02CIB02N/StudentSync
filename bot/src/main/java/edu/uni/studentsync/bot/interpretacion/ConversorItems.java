package edu.uni.studentsync.bot.interpretacion;

import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Evento;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Origen;
import edu.uni.studentsync.modelo.Recurrencia;
import edu.uni.studentsync.modelo.Tarea;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.Set;

/**
 * Convierte un ítem interpretado (JSON corto del parser o de la IA) en un objeto del modelo
 * con origen Bot. Si faltan datos, lanza IllegalArgumentException con un motivo para el usuario.
 */
public final class ConversorItems {

    /** Semanas que dura una clase repetida si el usuario no dice hasta cuándo (un ciclo). */
    public static final int SEMANAS_POR_DEFECTO = 16;
    private static final String LETRAS_DIAS = "LMXJVSD";

    private ConversorItems() { }

    /** Devuelve un Movimiento, una Actividad o una Tarea listos para registrar. */
    public static Object convertir(Interpretacion.Item item, int idUsuario, LocalDate hoy) {
        if (item.tipo == null || item.titulo == null || item.titulo.isBlank()) {
            throw new IllegalArgumentException("falta el tipo o la descripción");
        }
        return switch (item.tipo) {
            case "gasto", "ingreso" -> movimiento(item, idUsuario, hoy);
            case "tarea" -> tarea(item, idUsuario);
            case "clase", "examen", "evento" -> actividad(item, idUsuario, hoy);
            default -> throw new IllegalArgumentException("no sé registrar \"" + item.tipo + "\"");
        };
    }

    /** Patrón semanal del ítem ("rep": letras LMXJVSD), o null si no se repite. */
    public static Recurrencia recurrencia(Interpretacion.Item item, LocalDate inicio) {
        if (item.repite == null || item.repite.isBlank()) {
            return null;
        }
        Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
        for (char letra : item.repite.toUpperCase().toCharArray()) {
            int i = LETRAS_DIAS.indexOf(letra);
            if (i >= 0) {
                dias.add(DayOfWeek.of(i + 1));
            }
        }
        return dias.isEmpty() ? null : Recurrencia.semanal(dias, inicio.plusWeeks(SEMANAS_POR_DEFECTO));
    }

    private static Movimiento movimiento(Interpretacion.Item item, int idUsuario, LocalDate hoy) {
        if (item.monto == null || item.monto <= 0) {
            throw new IllegalArgumentException("falta el monto");
        }
        BigDecimal monto = BigDecimal.valueOf(item.monto).setScale(2, RoundingMode.HALF_UP);
        LocalDate fecha = item.fecha == null ? hoy : fecha(item.fecha);
        Movimiento m = "gasto".equals(item.tipo) ? new Gasto(idUsuario, monto, fecha, item.titulo.trim(), null)
                : new Ingreso(idUsuario, monto, fecha, item.titulo.trim());
        m.setOrigen(Origen.Bot);
        return m;
    }

    private static Tarea tarea(Interpretacion.Item item, int idUsuario) {
        LocalDateTime limite = null;
        if (item.fecha != null) {
            limite = fecha(item.fecha).atTime(item.horaInicio == null ? LocalTime.of(23, 59) : hora(item.horaInicio));
        }
        Tarea t = new Tarea(idUsuario, item.titulo, limite);
        t.setOrigen(Origen.Bot);
        return t;
    }

    private static Actividad actividad(Interpretacion.Item item, int idUsuario, LocalDate hoy) {
        LocalDate dia = primerDia(item, hoy);
        if (dia == null || item.horaInicio == null) {
            throw new IllegalArgumentException("falta la fecha o la hora de inicio");
        }
        LocalDateTime inicio = dia.atTime(hora(item.horaInicio));
        // sin hora de fin: las clases y exámenes suelen durar 2 horas, los eventos 1
        LocalDateTime fin = item.horaFin != null ? dia.atTime(hora(item.horaFin))
                : inicio.plusHours("evento".equals(item.tipo) ? 1 : 2);
        Actividad a = switch (item.tipo) {
            case "clase" -> {
                Clase c = new Clase(idUsuario, item.titulo, inicio, fin, item.lugar, null);
                c.setCurso(item.curso);
                yield c;
            }
            case "examen" -> {
                Examen e = new Examen(idUsuario, item.titulo, item.curso, inicio, fin);
                e.setLugar(item.lugar);
                yield e;
            }
            default -> new Evento(idUsuario, item.titulo, inicio, fin, item.lugar);
        };
        a.setOrigen(Origen.Bot);
        a.setRecordatorioMin("examen".equals(item.tipo) ? 1440 : 30);
        return a;
    }

    /**
     * Fecha de la actividad. Si se repite, la serie empieza el primer día marcado desde la fecha
     * indicada (o desde hoy si no la hay): así una foto del horario no necesita fechas.
     */
    private static LocalDate primerDia(Interpretacion.Item item, LocalDate hoy) {
        LocalDate desde = item.fecha == null ? null : fecha(item.fecha);
        Recurrencia r = recurrencia(item, desde == null ? hoy : desde);
        if (r == null) {
            return desde;
        }
        LocalDate inicio = desde == null ? hoy : desde;
        return r.fechasEntre(inicio, inicio, inicio.plusDays(6)).get(0);
    }

    private static LocalDate fecha(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("la fecha \"" + texto + "\" no es válida");
        }
    }

    private static LocalTime hora(String texto) {
        try {
            String t = texto.trim();
            return LocalTime.parse(t.length() == 4 ? "0" + t : t);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("la hora \"" + texto + "\" no es válida");
        }
    }
}
