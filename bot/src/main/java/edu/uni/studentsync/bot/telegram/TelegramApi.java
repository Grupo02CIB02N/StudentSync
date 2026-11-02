package edu.uni.studentsync.bot.telegram;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Cliente mínimo de la API de Telegram Bot con long polling:
 * el bot pregunta por mensajes nuevos, así que no necesita servidor público.
 * El token nunca se imprime en consola.
 */
public class TelegramApi {

    private static final int SEGUNDOS_ESPERA = 30;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();
    private final String urlBase;
    private final String urlArchivos;

    public TelegramApi(String token) {
        this.urlBase = "https://api.telegram.org/bot" + token + "/";
        this.urlArchivos = "https://api.telegram.org/file/bot" + token + "/";
    }

    /** Espera hasta 30 s por mensajes nuevos a partir del offset indicado. */
    public JsonArray obtenerActualizaciones(long offset) throws IOException, InterruptedException {
        String url = urlBase + "getUpdates?timeout=" + SEGUNDOS_ESPERA + "&offset=" + offset
                + "&allowed_updates=%5B%22message%22%5D";
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(SEGUNDOS_ESPERA + 10)).GET().build();
        return resultado(http.send(req, HttpResponse.BodyHandlers.ofString())).getAsJsonArray();
    }

    /** Envía un mensaje de texto al chat. */
    public void enviarMensaje(long chatId, String texto) throws IOException, InterruptedException {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("chat_id", chatId);
        cuerpo.addProperty("text", texto);
        HttpRequest req = HttpRequest.newBuilder(URI.create(urlBase + "sendMessage"))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(cuerpo))).build();
        resultado(http.send(req, HttpResponse.BodyHandlers.ofString()));
    }

    /**
     * Registra los comandos que Telegram muestra al escribir "/" o en el botón de menú del chat.
     * Recibe pares {comando, descripción}.
     */
    public void registrarComandos(List<String[]> comandos) throws IOException, InterruptedException {
        JsonArray lista = new JsonArray();
        for (String[] c : comandos) {
            JsonObject comando = new JsonObject();
            comando.addProperty("command", c[0]);
            comando.addProperty("description", c[1]);
            lista.add(comando);
        }
        JsonObject cuerpo = new JsonObject();
        cuerpo.add("commands", lista);
        HttpRequest req = HttpRequest.newBuilder(URI.create(urlBase + "setMyCommands"))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(cuerpo))).build();
        resultado(http.send(req, HttpResponse.BodyHandlers.ofString()));
    }

    /** Descarga un archivo (foto o nota de voz) a partir de su file_id. */
    public byte[] descargarArchivo(String fileId) throws IOException, InterruptedException {
        // el file_id viene de Telegram, pero se codifica igual antes de ponerlo en la URL (revisión OWASP)
        HttpRequest info = HttpRequest.newBuilder(URI.create(urlBase + "getFile?file_id="
                        + URLEncoder.encode(fileId, StandardCharsets.UTF_8)))
                .timeout(Duration.ofSeconds(20)).GET().build();
        String ruta = resultado(http.send(info, HttpResponse.BodyHandlers.ofString()))
                .getAsJsonObject().get("file_path").getAsString();
        HttpRequest descarga = HttpRequest.newBuilder(URI.create(urlArchivos + ruta))
                .timeout(Duration.ofSeconds(60)).GET().build();
        return http.send(descarga, HttpResponse.BodyHandlers.ofByteArray()).body();
    }

    /**
     * De las resoluciones que ofrece Telegram para una foto, elige la mayor que no supere
     * maxLado píxeles: suficiente para leer un cronograma y más barata en tokens.
     */
    public static JsonObject elegirFoto(JsonArray tamanos, int maxLado) {
        JsonObject elegida = tamanos.get(0).getAsJsonObject(); // la más pequeña
        for (JsonElement e : tamanos) {
            JsonObject foto = e.getAsJsonObject();
            int lado = Math.max(foto.get("width").getAsInt(), foto.get("height").getAsInt());
            if (lado <= maxLado) {
                elegida = foto;
            }
        }
        return elegida;
    }

    private static JsonElement resultado(HttpResponse<String> respuesta) throws IOException {
        JsonObject json = JsonParser.parseString(respuesta.body()).getAsJsonObject();
        if (!json.get("ok").getAsBoolean()) {
            throw new IOException("Telegram respondió error: " + json.get("description"));
        }
        return json.get("result");
    }
}
