package edu.uni.studentsync.bot.interpretacion;

import java.time.LocalDate;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Interpreta mensajes con formato simple sin llamar a la IA (0 tokens).
 * Ejemplos: "gasto 12.50 almuerzo", "g 8 pasaje", "ingreso 200 propina", "tarea leer cap 3".
 * Lo que no reconoce se envía a la IA.
 */
public class ParserLocal {

    private static final Pattern MOVIMIENTO = Pattern.compile(
            "^(gasto|gaste|gasté|g|ingreso|i)\\s+(?:s/\\.?\\s*)?(\\d+(?:[.,]\\d{1,2})?)\\s*(?:soles)?\\s*(?:en\\s+|de\\s+)?(.*)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern TAREA = Pattern.compile(
            "^(?:tarea|t|pendiente)\\s*:?\\s+(.+)$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /** Devuelve la interpretación si el texto tiene un formato conocido. */
    public Optional<Interpretacion> interpretar(String texto, LocalDate hoy) {
        if (texto == null) return Optional.empty();
        String limpio = texto.trim();

        Matcher mov = MOVIMIENTO.matcher(limpio);
        if (mov.matches()) {
            Interpretacion.Item item = new Interpretacion.Item();
            item.tipo = mov.group(1).toLowerCase().startsWith("i") ? "ingreso" : "gasto";
            item.monto = Double.parseDouble(mov.group(2).replace(',', '.'));
            item.titulo = mov.group(3).isBlank() ? "(sin descripción)" : mov.group(3).trim();
            item.fecha = hoy.toString();
            return Optional.of(unico(item));
        }

        Matcher tarea = TAREA.matcher(limpio);
        if (tarea.matches()) {
            Interpretacion.Item item = new Interpretacion.Item();
            item.tipo = "tarea";
            item.titulo = tarea.group(1).trim();
            return Optional.of(unico(item));
        }
        return Optional.empty();
    }

    private static Interpretacion unico(Interpretacion.Item item) {
        Interpretacion i = new Interpretacion();
        i.items.add(item);
        return i;
    }
}
