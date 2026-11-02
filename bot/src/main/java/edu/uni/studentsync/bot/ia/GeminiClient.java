package edu.uni.studentsync.bot.ia;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import edu.uni.studentsync.bot.interpretacion.Interpretacion;
import edu.uni.studentsync.config.Configuracion;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

/**
 * Cliente mínimo de la API REST de Gemini (generateContent), configurado para
 * gastar los menos tokens posibles (ver docs/PROYECTO.md, sección 6).
 */
public class GeminiClient {

    private static final String URL_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";

    /** Resultado de una llamada: la interpretación y los tokens consumidos (para CapturaBot). */
    public record Resultado(Interpretacion interpretacion, int tokensEntrada, int tokensSalida) { }

    /** La respuesta se cortó por el techo de tokens: la imagen o el audio traían demasiados datos. */
    public static class RespuestaIncompletaException extends IOException {
        public RespuestaIncompletaException(String mensaje) { super(mensaje); }
    }

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();
    private final String apiKey = Configuracion.obtener("gemini.apiKey");
    // texto: modelo ligero y barato; fotos y audios: uno más preciso para leer horarios (configurable)
    private final String modelo = Configuracion.obtener("gemini.modelo", "gemini-2.5-flash-lite");
    private final String modeloArchivos = Configuracion.obtener("gemini.modeloArchivos", "gemini-2.5-flash");
    private final int maxTokensSalida = Configuracion.obtenerEntero("gemini.maxTokensSalida", 512);
    private final int maxTokensSalidaArchivos = Configuracion.obtenerEntero("gemini.maxTokensSalidaArchivos", 2048);
    private final int presupuestoRazonamiento = Configuracion.obtenerEntero("gemini.thinkingBudget", 0);
    private final String resolucionMedios = Configuracion.obtener("gemini.mediaResolution", "");

    /**
     * Interpreta texto y, opcionalmente, un archivo (imagen o audio).
     * Cada llamada es independiente: no se envía historial de conversación.
     */
    public Resultado interpretar(String contexto, String textoUsuario, byte[] archivo, String mimeType)
            throws IOException, InterruptedException {
        String modeloUsado = archivo == null ? modelo : modeloArchivos;
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL_BASE + modeloUsado + ":generateContent"))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(cuerpo(contexto, textoUsuario, archivo, mimeType))))
                .build();

        HttpResponse<String> respuesta = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() != 200) {
            throw new IOException("Gemini respondió HTTP " + respuesta.statusCode() + ": " + respuesta.body());
        }
        return leerResultado(JsonParser.parseString(respuesta.body()).getAsJsonObject(), modeloUsado);
    }

    private JsonObject cuerpo(String contexto, String textoUsuario, byte[] archivo, String mimeType) {
        JsonArray partes = new JsonArray();
        partes.add(texto(contexto + (textoUsuario == null || textoUsuario.isBlank() ? "" : "\n" + textoUsuario)));
        if (archivo != null) {
            JsonObject datos = new JsonObject();
            datos.addProperty("mime_type", mimeType);
            datos.addProperty("data", Base64.getEncoder().encodeToString(archivo));
            JsonObject parte = new JsonObject();
            parte.add("inline_data", datos);
            partes.add(parte);
        }
        JsonObject contenido = new JsonObject();
        contenido.addProperty("role", "user");
        contenido.add("parts", partes);
        JsonArray contenidos = new JsonArray();
        contenidos.add(contenido);

        JsonObject sistema = new JsonObject();
        JsonArray partesSistema = new JsonArray();
        partesSistema.add(texto(PromptsIA.SISTEMA));
        sistema.add("parts", partesSistema);

        JsonObject config = new JsonObject();
        config.addProperty("temperature", 0);
        config.addProperty("maxOutputTokens", archivo == null ? maxTokensSalida : maxTokensSalidaArchivos);
        config.addProperty("responseMimeType", "application/json");
        config.add("responseSchema", PromptsIA.esquema());
        if (archivo != null && !resolucionMedios.isBlank()) {
            config.addProperty("mediaResolution", resolucionMedios);
        }
        if (presupuestoRazonamiento >= 0) {   // -1 = no enviar (modelos sin esta opción)
            JsonObject pensamiento = new JsonObject();
            pensamiento.addProperty("thinkingBudget", presupuestoRazonamiento);
            config.add("thinkingConfig", pensamiento);
        }

        JsonObject cuerpo = new JsonObject();
        cuerpo.add("systemInstruction", sistema);
        cuerpo.add("contents", contenidos);
        cuerpo.add("generationConfig", config);
        return cuerpo;
    }

    private Resultado leerResultado(JsonObject json, String modeloUsado) throws IOException {
        JsonArray candidatos = json.getAsJsonArray("candidates");
        if (candidatos == null || candidatos.isEmpty()) {
            throw new IOException("Gemini no devolvió candidatos: " + json);
        }
        JsonObject candidato = candidatos.get(0).getAsJsonObject();
        if (candidato.has("finishReason") && "MAX_TOKENS".equals(candidato.get("finishReason").getAsString())) {
            throw new RespuestaIncompletaException("La respuesta superó el techo de tokens de salida");
        }
        String textoJson = candidato
                .getAsJsonObject("content").getAsJsonArray("parts")
                .get(0).getAsJsonObject().get("text").getAsString();
        Interpretacion interpretacion = gson.fromJson(textoJson, Interpretacion.class);
        interpretacion.ordenarHoras(); // red de seguridad: hi siempre antes que hf

        JsonObject uso = json.getAsJsonObject("usageMetadata");
        int entrada = entero(uso, "promptTokenCount");
        int salida = entero(uso, "candidatesTokenCount") + entero(uso, "thoughtsTokenCount");
        System.out.printf("[IA] modelo=%s tokens entrada=%d salida=%d%n", modeloUsado, entrada, salida);
        return new Resultado(interpretacion, entrada, salida);
    }

    private static int entero(JsonObject o, String campo) {
        return o != null && o.has(campo) ? o.get(campo).getAsInt() : 0;
    }

    private static JsonObject texto(String t) {
        JsonObject parte = new JsonObject();
        parte.addProperty("text", t);
        return parte;
    }
}
