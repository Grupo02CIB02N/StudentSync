package edu.uni.studentsync.bot.interpretacion;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Interpreta mensajes con formato simple sin llamar a la IA (0 tokens).
 * Ejemplos: "gasto 12.50 almuerzo", "g 8 pasaje ayer", "ingreso 200 propina",
 * "tarea leer cap 3 para el viernes". Lo que no reconoce se envía a la IA.
 */
public class ParserLocal {

    private static final Pattern MOVIMIENTO = Pattern.compile(
            "^(gasto|gaste|gasté|g|ingreso|i)\\s+(?:s/\\.?\\s*)?(\\d+(?:[.,]\\d{1,2})?)\\s*(?:soles)?\\s*(?:en\\s+|de\\s+)?(.*)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern TAREA = Pattern.compile(
            "^(?:tarea|t|pendiente)\\s*:?\\s+(.+)$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    /** Fecha al final del texto: "ayer", "para mañana", "el viernes", "para el 15/11". */
    private static final Pattern FECHA_FINAL = Pattern.compile(
            "(?:^|\\s+)(?:para\\s+)?(?:el\\s+)?(hoy|anteayer|ayer|pasado\\s+ma[ñn]ana|ma[ñn]ana|lunes|martes|mi[ée]rcoles"
                    + "|jueves|viernes|s[áa]bado|domingo|(\\d{1,2})/(\\d{1,2}))$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Map<String, DayOfWeek> DIAS = Map.of(
            "lunes", DayOfWeek.MONDAY, "martes", DayOfWeek.TUESDAY, "miercoles", DayOfWeek.WEDNESDAY,
            "jueves", DayOfWeek.THURSDAY, "viernes", DayOfWeek.FRIDAY, "sabado", DayOfWeek.SATURDAY,
            "domingo", DayOfWeek.SUNDAY);

    /** Devuelve la interpretación si el texto tiene un formato conocido. */
    public Optional<Interpretacion> interpretar(String texto, LocalDate hoy) {
        if (texto == null) return Optional.empty();
        String limpio = texto.trim();

        Matcher mov = MOVIMIENTO.matcher(limpio);
        if (mov.matches()) {
            Interpretacion.Item item = new Interpretacion.Item();
            item.tipo = mov.group(1).toLowerCase().startsWith("i") ? "ingreso" : "gasto";
            item.monto = Double.parseDouble(mov.group(2).replace(',', '.'));
            String descripcion = mov.group(3).trim();
            LocalDate fecha = hoy;
            Matcher f = FECHA_FINAL.matcher(descripcion);
            if (f.find() && resolverFecha(f, hoy, false) != null) {
                fecha = resolverFecha(f, hoy, false);
                descripcion = descripcion.substring(0, f.start()).trim();
            }
            item.titulo = descripcion.isBlank() ? "(sin descripción)" : descripcion;
            item.fecha = fecha.toString();
            return Optional.of(unico(item));
        }

        Matcher tarea = TAREA.matcher(limpio);
        if (tarea.matches()) {
            Interpretacion.Item item = new Interpretacion.Item();
            item.tipo = "tarea";
            String titulo = tarea.group(1).trim();
            Matcher f = FECHA_FINAL.matcher(titulo);
            if (f.find() && f.start() > 0 && resolverFecha(f, hoy, true) != null) {
                item.fecha = resolverFecha(f, hoy, true).toString();
                titulo = titulo.substring(0, f.start()).trim();
            }
            item.titulo = titulo;
            return Optional.of(unico(item));
        }
        return Optional.empty();
    }

    /**
     * Convierte la expresión encontrada en una fecha. Un día de la semana se toma hacia el
     * pasado en los movimientos (ya ocurrieron) y hacia el futuro en las tareas (fecha límite).
     * Devuelve null si la fecha no existe (por ejemplo, 31/02).
     */
    static LocalDate resolverFecha(Matcher f, LocalDate hoy, boolean haciaAdelante) {
        if (f.group(2) != null) {
            try {
                return LocalDate.of(hoy.getYear(), Integer.parseInt(f.group(3)), Integer.parseInt(f.group(2)));
            } catch (DateTimeException ex) {
                return null;
            }
        }
        String palabra = sinTildes(f.group(1).toLowerCase().replaceAll("\\s+", " "));
        return switch (palabra) {
            case "hoy" -> hoy;
            case "ayer" -> hoy.minusDays(1);
            case "anteayer" -> hoy.minusDays(2);
            case "manana" -> hoy.plusDays(1);
            case "pasado manana" -> hoy.plusDays(2);
            default -> hoy.with(haciaAdelante ? TemporalAdjusters.next(DIAS.get(palabra))
                    : TemporalAdjusters.previousOrSame(DIAS.get(palabra)));
        };
    }

    private static String sinTildes(String s) {
        return s.replace('á', 'a').replace('é', 'e').replace('ñ', 'n');
    }

    private static Interpretacion unico(Interpretacion.Item item) {
        Interpretacion i = new Interpretacion();
        i.items.add(item);
        return i;
    }
}
