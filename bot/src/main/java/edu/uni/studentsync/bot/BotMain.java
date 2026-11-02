package edu.uni.studentsync.bot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.uni.studentsync.bot.ia.GeminiClient;
import edu.uni.studentsync.bot.ia.PromptsIA;
import edu.uni.studentsync.bot.interpretacion.Interpretacion;
import edu.uni.studentsync.bot.interpretacion.ParserLocal;
import edu.uni.studentsync.bot.telegram.TelegramApi;
import edu.uni.studentsync.config.Configuracion;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Origen;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Bot de Telegram de StudentSync. Flujo: mensaje → parser local o IA → el bot muestra
 * lo que entendió → el usuario confirma → se registra con los DAO del core.
 */
public class BotMain {

    private static final Set<String> RESPUESTAS_SI = Set.of("si", "sí", "ok", "dale", "confirmo", "s");
    private static final Set<String> RESPUESTAS_NO = Set.of("no", "cancelar", "n");
    /** Ejemplos que el parser local entiende sin IA (0 tokens). */
    private static final String AYUDA = """
            Estos mensajes los entiendo al instante:
            • gasto 12.50 almuerzo
            • g 8 pasaje ayer
            • gasto 15 taxi el lunes
            • ingreso 200 propina
            • tarea leer cap 3 para mañana
            • tarea informe para el viernes
            • tarea monografía para el 15/11

            Para lo demás (horarios, exámenes, reuniones) escríbeme con tus palabras,
            mándame la foto de tu cronograma o una nota de voz.
            Siempre te muestro lo que entendí y solo registro si respondes "sí".""";

    private final TelegramApi telegram = new TelegramApi(Configuracion.obtener("telegram.token"));
    private final ParserLocal parser = new ParserLocal();
    private final VinculoTelegramDAO vinculoDAO = new VinculoTelegramDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final int maxLadoFoto = Configuracion.obtenerEntero("bot.maxLadoFotoPx", 1280);
    private final int maxSegundosVoz = Configuracion.obtenerEntero("bot.maxSegundosVoz", 60);
    private GeminiClient gemini; // se crea al primer uso: el bot funciona sin API key para texto simple

    /** Interpretaciones que esperan "sí" o "no" del usuario, por chat. */
    private final Map<Long, Interpretacion> pendientes = new HashMap<>();

    public static void main(String[] args) {
        new BotMain().ejecutar();
    }

    private void ejecutar() {
        System.out.println("Bot de StudentSync iniciado. Ctrl+C para detener.");
        long offset = 0;
        while (true) {
            try {
                JsonArray actualizaciones = telegram.obtenerActualizaciones(offset);
                for (JsonElement e : actualizaciones) {
                    JsonObject update = e.getAsJsonObject();
                    offset = update.get("update_id").getAsLong() + 1;
                    if (update.has("message")) {
                        atenderSeguro(update.getAsJsonObject("message"));
                    }
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                System.err.println("Error consultando Telegram: " + ex.getMessage());
                dormir(5_000);
            }
        }
    }

    /** Un mensaje que falla nunca detiene el bot; el usuario recibe un mensaje genérico. */
    private void atenderSeguro(JsonObject mensaje) {
        long chatId = mensaje.getAsJsonObject("chat").get("id").getAsLong();
        try {
            atender(chatId, mensaje);
        } catch (Exception ex) {
            ex.printStackTrace(); // detalle en consola, no en el chat
            responder(chatId, "Ocurrió un problema procesando tu mensaje. Intenta nuevamente.");
        }
    }

    private void atender(long chatId, JsonObject mensaje) throws Exception {
        String texto = mensaje.has("text") ? mensaje.get("text").getAsString().trim()
                : mensaje.has("caption") ? mensaje.get("caption").getAsString().trim() : "";

        if (texto.startsWith("/start")) {
            responder(chatId, "¡Hola! Soy el asistente de StudentSync.\n"
                    + "1) En la app ve a Cuenta → Vincular Telegram.\n"
                    + "2) Envíame /vincular CODIGO.\n"
                    + "Luego puedes escribirme \"gasto 12.50 almuerzo\" o enviarme la foto de tu cronograma.\n"
                    + "Escribe /ayuda para ver más ejemplos.");
            return;
        }
        if (texto.startsWith("/ayuda")) {
            responder(chatId, AYUDA);
            return;
        }
        if (texto.startsWith("/vincular")) {
            String codigo = texto.substring("/vincular".length()).trim();
            boolean ok = !codigo.isEmpty() && vinculoDAO.vincular(codigo, chatId);
            responder(chatId, ok ? "Cuenta vinculada. ¡Ya puedes registrar desde aquí!"
                    : "Código inválido o vencido. Genera uno nuevo desde la app.");
            return;
        }

        Integer idUsuario = vinculoDAO.buscarUsuarioPorChat(chatId);
        if (idUsuario == null) {
            responder(chatId, "Primero vincula tu cuenta: en la app ve a Cuenta → Vincular Telegram.");
            return;
        }

        // Confirmación: se resuelve localmente, nunca va a la IA
        String respuesta = texto.toLowerCase();
        if (pendientes.containsKey(chatId) && (RESPUESTAS_SI.contains(respuesta) || RESPUESTAS_NO.contains(respuesta))) {
            Interpretacion pendiente = pendientes.remove(chatId);
            responder(chatId, RESPUESTAS_SI.contains(respuesta) ? registrar(idUsuario, pendiente) : "Listo, no registré nada.");
            return;
        }

        Interpretacion interpretacion = interpretar(chatId, mensaje, texto);
        if (interpretacion == null) {
            return; // ya se respondió al usuario
        }
        if (interpretacion.estaVacia()) {
            responder(chatId, "No encontré nada para registrar."
                    + (interpretacion.duda != null ? " " + interpretacion.duda : ""));
            return;
        }
        pendientes.put(chatId, interpretacion);
        responder(chatId, interpretacion.describir());
    }

    /** Intenta primero el parser local (0 tokens); si no aplica, usa la IA. */
    private Interpretacion interpretar(long chatId, JsonObject mensaje, String texto) throws Exception {
        LocalDate hoy = LocalDate.now();
        boolean tieneFoto = mensaje.has("photo");
        boolean tieneVoz = mensaje.has("voice");

        if (!tieneFoto && !tieneVoz) {
            Optional<Interpretacion> local = parser.interpretar(texto, hoy);
            if (local.isPresent()) {
                return local.get(); // TODO Sprint 2 (I1): guardar CapturaBot con procesadoPor = 'Local'
            }
            if (texto.isEmpty()) {
                responder(chatId, "Envíame texto, una foto o una nota de voz.");
                return null;
            }
        }

        byte[] archivo = null;
        String mime = null;
        if (tieneFoto) {
            // TODO Sprint 3 (I1): si file_unique_id ya está en CapturaBot, reutilizar (caché, 0 tokens)
            JsonObject foto = TelegramApi.elegirFoto(mensaje.getAsJsonArray("photo"), maxLadoFoto);
            archivo = telegram.descargarArchivo(foto.get("file_id").getAsString());
            mime = "image/jpeg";
        } else if (tieneVoz) {
            JsonObject voz = mensaje.getAsJsonObject("voice");
            if (voz.get("duration").getAsInt() > maxSegundosVoz) {
                responder(chatId, "La nota de voz es muy larga. Envía una de máximo " + maxSegundosVoz + " segundos.");
                return null;
            }
            archivo = telegram.descargarArchivo(voz.get("file_id").getAsString());
            mime = voz.has("mime_type") ? voz.get("mime_type").getAsString() : "audio/ogg";
        }

        // TODO Sprint 3 (I1): verificar la cuota diaria de llamadas a la IA (CapturaBot)
        // TODO Sprint 2 (I5): enviar los nombres de categorías del usuario (CategoriaDAO)
        GeminiClient.Resultado r = gemini().interpretar(PromptsIA.contexto(hoy, List.of()), texto, archivo, mime);
        // TODO Sprint 2 (I1): guardar CapturaBot con procesadoPor = 'IA' y los tokens de r
        return r.interpretacion();
    }

    /** Registra lo confirmado. Por ahora solo ingresos y gastos; actividades y tareas llegan en el Sprint 2. */
    private String registrar(int idUsuario, Interpretacion interpretacion) throws Exception {
        int registrados = 0;
        int omitidos = 0;
        for (Interpretacion.Item item : interpretacion.items) {
            if (("gasto".equals(item.tipo) || "ingreso".equals(item.tipo)) && item.monto != null && item.monto > 0) {
                LocalDate fecha = item.fecha != null ? LocalDate.parse(item.fecha) : LocalDate.now();
                BigDecimal monto = BigDecimal.valueOf(item.monto);
                Movimiento m = "gasto".equals(item.tipo)
                        ? new Gasto(idUsuario, monto, fecha, item.titulo, null)
                        : new Ingreso(idUsuario, monto, fecha, item.titulo);
                m.setOrigen(Origen.Bot);
                movimientoDAO.registrar(m);
                registrados++;
            } else {
                omitidos++; // TODO Sprint 2 (I3/I2): ActividadDAO y TareaDAO
            }
        }
        String msg = "Registré " + registrados + " elemento(s).";
        return omitidos == 0 ? msg : msg + " " + omitidos + " aún no se pueden registrar desde el bot (próximo sprint).";
    }

    private GeminiClient gemini() {
        if (gemini == null) {
            gemini = new GeminiClient();
        }
        return gemini;
    }

    private void responder(long chatId, String texto) {
        try {
            telegram.enviarMensaje(chatId, texto);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            System.err.println("No se pudo responder al chat: " + ex.getMessage());
        }
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
