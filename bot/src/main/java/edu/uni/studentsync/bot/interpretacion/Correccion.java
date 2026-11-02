package edu.uni.studentsync.bot.interpretacion;

import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Correcciones simples sobre lo que el bot entendió, resueltas sin IA (0 tokens):
 * "corrige: hora 10:00", "corrige monto 15", "corrige 2 fecha mañana", "corrige: título Parcial de Física",
 * "corrige: invierte las horas". El número opcional indica el ítem (1 por defecto).
 */
public final class Correccion {

    private static final Pattern FORMATO = Pattern.compile(
            "^corrige\\s*:?\\s*(?:(\\d+)\\s+)?(hora|fin|monto|fecha|t[íi]tulo|categor[íi]a|curso)\\s*:?\\s+(.+)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern HORA = Pattern.compile("(\\d{1,2})(?::(\\d{2}))?");
    private static final Pattern FECHA_ISO = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    /** "invierte", "intercambia", "al revés", "el orden": las horas de inicio y fin quedaron cruzadas. */
    private static final Pattern INVERTIR = Pattern.compile("invi?ert|intercambi|al rev[eé]s|\\borden",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private Correccion() { }

    /** Indica si el mensaje empieza como una corrección. */
    public static boolean esCorreccion(String texto) {
        return texto != null && texto.trim().toLowerCase().startsWith("corrige");
    }

    /**
     * Aplica la corrección a la interpretación. Devuelve true si la entendió;
     * false si hay que pedírsela a la IA.
     */
    public static boolean aplicar(Interpretacion interpretacion, String texto, LocalDate hoy) {
        if (INVERTIR.matcher(texto).find() && !interpretacion.estaVacia()
                && interpretacion.items.stream().anyMatch(i -> i.horaInicio != null && i.horaFin != null)) {
            interpretacion.ordenarHoras(); // inicio siempre antes que fin
            return true;
        }
        Matcher m = FORMATO.matcher(texto.trim());
        if (!m.matches() || interpretacion.estaVacia()) {
            return false;
        }
        int indice = m.group(1) == null ? 0 : Integer.parseInt(m.group(1)) - 1;
        if (indice < 0 || indice >= interpretacion.items.size()) {
            return false;
        }
        Interpretacion.Item item = interpretacion.items.get(indice);
        String valor = m.group(3).trim();
        return switch (m.group(2).toLowerCase().replace('í', 'i')) {
            case "hora" -> asignarHora(valor, h -> item.horaInicio = h);
            case "fin" -> asignarHora(valor, h -> item.horaFin = h);
            case "monto" -> asignarMonto(item, valor);
            case "fecha" -> asignarFecha(item, valor, hoy);
            case "titulo" -> { item.titulo = valor; yield true; }
            case "categoria" -> { item.categoria = valor; yield true; }
            default -> { item.curso = valor; yield true; }
        };
    }

    private static boolean asignarHora(String valor, Consumer<String> destino) {
        Matcher h = HORA.matcher(valor);
        if (!h.matches() || Integer.parseInt(h.group(1)) > 23 || (h.group(2) != null && Integer.parseInt(h.group(2)) > 59)) {
            return false;
        }
        destino.accept(String.format("%02d:%s", Integer.parseInt(h.group(1)), h.group(2) == null ? "00" : h.group(2)));
        return true;
    }

    private static boolean asignarMonto(Interpretacion.Item item, String valor) {
        try {
            double monto = Double.parseDouble(valor.replaceFirst("(?i)^s/\\.?\\s*", "").replace(',', '.'));
            if (monto <= 0) {
                return false;
            }
            item.monto = monto;
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    /** Acepta YYYY-MM-DD o las mismas expresiones del parser local ("mañana", "el viernes", "15/11"). */
    private static boolean asignarFecha(Interpretacion.Item item, String valor, LocalDate hoy) {
        if (FECHA_ISO.matcher(valor).matches()) {
            item.fecha = valor;
            return true;
        }
        // se reutiliza el parser local con una tarea ficticia: hacia el futuro, como una corrección de agenda
        return new ParserLocal().interpretar("tarea x " + valor, hoy)
                .map(i -> i.items.get(0).fecha)
                .map(f -> { item.fecha = f; return true; })
                .orElse(false);
    }
}
