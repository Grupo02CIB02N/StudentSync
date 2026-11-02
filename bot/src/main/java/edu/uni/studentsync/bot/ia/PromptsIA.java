package edu.uni.studentsync.bot.ia;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Prompt de sistema y esquema JSON. Ambos se envían en cada llamada,
 * por eso son cortos: cada palabra aquí se paga en todas las capturas.
 */
public final class PromptsIA {

    public static final String SISTEMA =
            "Extraes registros de agenda y finanzas de un estudiante peruano. "
            + "Responde solo con el JSON del esquema. Fechas YYYY-MM-DD, horas HH:MM (24h), montos en soles. "
            + "hi es la hora de inicio y hf la de fin: hi siempre es menor que hf. "
            + "Horario semanal: un ítem por curso y tipo de sesión, con los días que tienen la misma hora en rep (LMXJVSD); "
            + "c = código del curso, l = aula; si el bloque dice T, P o L agrega Teoría, Práctica o Laboratorio al título. "
            + "Si el usuario indica qué cursos o datos tomar, ignora el resto. "
            + "No inventes: omite el campo que no conozcas. Si algo es ambiguo, explícalo breve en d.";

    private PromptsIA() { }

    /** Contexto mínimo por llamada: fecha actual y nombres de categorías (nunca montos ni historial). */
    public static String contexto(LocalDate hoy, List<String> categorias) {
        String dia = hoy.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es", "PE"));
        String ctx = "Hoy: " + hoy + " (" + dia + ").";
        return categorias.isEmpty() ? ctx : ctx + " Categorías: " + String.join(", ", categorias) + ".";
    }

    /** Esquema de salida estructurada (subconjunto OpenAPI que acepta Gemini). */
    public static JsonObject esquema() {
        JsonObject item = objeto();
        JsonObject props = new JsonObject();
        JsonObject tipo = campo("STRING");
        JsonArray tipos = new JsonArray();
        for (String t : new String[]{"gasto", "ingreso", "clase", "examen", "evento", "tarea"}) tipos.add(t);
        tipo.add("enum", tipos);
        props.add("t", tipo);
        props.add("ti", campo("STRING"));
        props.add("m", campo("NUMBER"));
        props.add("f", campo("STRING"));
        props.add("hi", campo("STRING"));
        props.add("hf", campo("STRING"));
        props.add("c", campo("STRING"));
        props.add("l", campo("STRING"));
        props.add("cat", campo("STRING"));
        props.add("rep", campo("STRING"));
        item.add("properties", props);
        item.add("required", lista("t", "ti"));
        // sin este orden Gemini escribe los campos alfabéticamente (hf antes que hi) y confunde las horas
        item.add("propertyOrdering", lista("t", "ti", "c", "l", "f", "hi", "hf", "rep", "m", "cat"));

        JsonObject arreglo = campo("ARRAY");
        arreglo.add("items", item);

        JsonObject raiz = objeto();
        JsonObject propsRaiz = new JsonObject();
        propsRaiz.add("items", arreglo);
        propsRaiz.add("d", campo("STRING"));
        raiz.add("properties", propsRaiz);
        raiz.add("required", lista("items"));
        raiz.add("propertyOrdering", lista("items", "d"));
        return raiz;
    }

    private static JsonObject objeto() { return campo("OBJECT"); }

    private static JsonObject campo(String tipo) {
        JsonObject o = new JsonObject();
        o.addProperty("type", tipo);
        return o;
    }

    private static JsonArray lista(String... valores) {
        JsonArray a = new JsonArray();
        for (String v : valores) a.add(v);
        return a;
    }
}
