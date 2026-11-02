package edu.uni.studentsync.bot;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.uni.studentsync.bot.ia.GeminiClient;
import edu.uni.studentsync.bot.ia.PromptsIA;
import edu.uni.studentsync.bot.interpretacion.Correccion;
import edu.uni.studentsync.bot.interpretacion.Interpretacion;
import edu.uni.studentsync.bot.interpretacion.ParserLocal;
import edu.uni.studentsync.bot.telegram.TelegramApi;
import edu.uni.studentsync.config.Configuracion;
import edu.uni.studentsync.datos.CapturaBotDAO;
import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.modelo.CapturaBot;
import edu.uni.studentsync.modelo.CapturaBot.Procesador;
import edu.uni.studentsync.modelo.CapturaBot.TipoEntrada;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Bot de Telegram de StudentSync. Flujo: mensaje → parser local o IA → el bot muestra
 * lo que entendió → el usuario confirma o corrige → se registra con los DAO del core.
 * Cada interpretación queda en CapturaBot con su costo en tokens (RNF-04, RNF-05).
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
            Siempre te muestro lo que entendí y solo registro si respondes "sí".
            Si algo salió mal, corrígelo así: "corrige: hora 10:00", "corrige monto 15",
            "corrige 2 fecha mañana" (el número es el ítem) o "corrige: invierte las horas".
            Escribe /menu para ver todas las opciones.""";

    /** Interpretación que espera "sí", "no" o una corrección, con su fila en CapturaBot (0 si no se guardó). */
    private record Pendiente(Interpretacion interpretacion, int idCaptura, boolean corregida) { }

    private final TelegramApi telegram = new TelegramApi(Configuracion.obtener("telegram.token"));
    private final ParserLocal parser = new ParserLocal();
    private final Gson gson = new Gson();
    private final VinculoTelegramDAO vinculoDAO = new VinculoTelegramDAO();
    private final CapturaBotDAO capturaDAO = new CapturaBotDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final RegistradorBot registrador = new RegistradorBot();
    private final MenuBot menu = new MenuBot();
    private final int maxLadoFoto = Configuracion.obtenerEntero("bot.maxLadoFotoPx", 1280);
    private final int maxSegundosVoz = Configuracion.obtenerEntero("bot.maxSegundosVoz", 60);
    private final int cuotaDiariaIA = Configuracion.obtenerEntero("bot.cuotaDiariaIA", 30);
    private GeminiClient gemini; // se crea al primer uso: el bot funciona sin API key para texto simple

    private final Map<Long, Pendiente> pendientes = new HashMap<>();

    public static void main(String[] args) {
        new BotMain().ejecutar();
    }

    private void ejecutar() {
        new ServicioRecordatorios(telegram).iniciar();
        try {
            telegram.registrarComandos(MenuBot.COMANDOS); // menú "/" del chat
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return;
        } catch (Exception ex) {
            System.err.println("No se pudo registrar el menú de comandos: " + ex.getMessage());
        }
        System.out.println("Bot de StudentSync iniciado (con recordatorios). Ctrl+C para detener.");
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
        if (atenderComando(chatId, texto)) {
            return;
        }
        Integer idUsuario = vinculoDAO.buscarUsuarioPorChat(chatId);
        if (idUsuario == null) {
            responder(chatId, "Primero vincula tu cuenta: en la app ve a Cuenta → Vincular Telegram.");
            return;
        }
        String instantanea = menu.responder(texto, idUsuario, LocalDateTime.now());
        if (instantanea != null) {
            responder(chatId, instantanea); // /hoy, /tareas, /saldo: 0 tokens
            return;
        }

        // Confirmación y correcciones simples: se resuelven localmente, nunca van a la IA
        Pendiente pendiente = pendientes.get(chatId);
        String respuesta = texto.toLowerCase();
        if (pendiente != null && (RESPUESTAS_SI.contains(respuesta) || RESPUESTAS_NO.contains(respuesta))) {
            pendientes.remove(chatId);
            responder(chatId, RESPUESTAS_SI.contains(respuesta) ? confirmar(chatId, idUsuario, pendiente) : rechazar(pendiente));
            return;
        }
        if (pendiente != null && esCorreccionDe(mensaje, texto)) {
            corregir(chatId, idUsuario, pendiente, texto);
            return;
        }

        Pendiente nueva = interpretar(chatId, idUsuario, mensaje, texto);
        if (nueva == null) {
            return; // ya se respondió al usuario
        }
        if (pendiente != null) {
            resolverCaptura(pendiente.idCaptura(), "Rechazada"); // el usuario pasó a otro mensaje
        }
        mostrar(chatId, nueva);
    }

    /**
     * Con algo pendiente de confirmar, un texto que empieza con "corrige" o que el parser local no
     * reconoce como un registro nuevo se toma como corrección ("las horas están al revés").
     */
    private boolean esCorreccionDe(JsonObject mensaje, String texto) {
        if (Correccion.esCorreccion(texto)) {
            return true;
        }
        boolean esArchivo = mensaje.has("photo") || mensaje.has("voice");
        return !esArchivo && !texto.isEmpty() && !texto.startsWith("/")
                && parser.interpretar(texto, LocalDate.now()).isEmpty();
    }

    /** Comandos que no necesitan cuenta vinculada. Devuelve true si el texto era uno de ellos. */
    private boolean atenderComando(long chatId, String texto) throws SQLException {
        if (texto.startsWith("/start")) {
            responder(chatId, "¡Hola! Soy el asistente de StudentSync.\n"
                    + "1) En la app ve a Cuenta → Vincular Telegram.\n"
                    + "2) Envíame /vincular CODIGO.\n"
                    + "Luego puedes escribirme \"gasto 12.50 almuerzo\" o enviarme la foto de tu cronograma.\n"
                    + "Escribe /menu para ver todas las opciones.");
            return true;
        }
        if (MenuBot.comando(texto).equals("/menu")) {
            Integer idUsuario = vinculoDAO.buscarUsuarioPorChat(chatId);
            int usadas = idUsuario == null ? -1 : capturaDAO.contarLlamadasIAHoy(idUsuario);
            responder(chatId, MenuBot.menu(usadas, cuotaDiariaIA, maxSegundosVoz));
            return true;
        }
        if (texto.startsWith("/ayuda")) {
            responder(chatId, AYUDA);
            return true;
        }
        if (texto.startsWith("/vincular")) {
            String codigo = texto.substring("/vincular".length()).trim();
            boolean ok = !codigo.isEmpty() && vinculoDAO.vincular(codigo, chatId);
            responder(chatId, ok ? "Cuenta vinculada. ¡Ya puedes registrar desde aquí!"
                    : "Código inválido o vencido. Genera uno nuevo desde la app.");
            return true;
        }
        return false;
    }

    /** Muestra lo entendido y lo deja esperando confirmación; si no hay nada, cierra la captura. */
    private void mostrar(long chatId, Pendiente p) {
        Interpretacion i = p.interpretacion();
        if (i.estaVacia()) {
            resolverCaptura(p.idCaptura(), "Rechazada");
            responder(chatId, "No encontré nada para registrar." + (i.duda != null ? " " + i.duda : ""));
            return;
        }
        pendientes.put(chatId, p);
        responder(chatId, i.describir() + "\n(Si algo está mal, dime qué cambiar, por ejemplo \"corrige: hora 10:00\".)");
    }

    private String confirmar(long chatId, int idUsuario, Pendiente p) throws SQLException {
        LocalDate hoy = LocalDate.now();
        List<String> problemas = registrador.validar(p.interpretacion(), idUsuario, hoy);
        if (!problemas.isEmpty()) {
            pendientes.put(chatId, p); // sigue pendiente para que lo corrija
            return "Todavía no puedo registrarlo:\n" + String.join("\n", problemas)
                    + "\nCorrígelo (por ejemplo \"corrige: hora 10:00\") o responde \"no\" para descartarlo.";
        }
        int guardados = registrador.registrar(p.interpretacion(), idUsuario, hoy);
        resolverCaptura(p.idCaptura(), p.corregida() ? "Corregida" : "Confirmada");
        return "Listo, registré " + guardados + (guardados == 1 ? " elemento." : " elementos.") + " Ya aparece en la app.";
    }

    private String rechazar(Pendiente p) {
        resolverCaptura(p.idCaptura(), "Rechazada");
        return "Listo, no registré nada.";
    }

    /** Aplica la corrección localmente; si no se entiende, la IA rehace el JSON con la corrección. */
    private void corregir(long chatId, int idUsuario, Pendiente p, String texto) throws Exception {
        if (Correccion.aplicar(p.interpretacion(), texto, LocalDate.now())) {
            mostrar(chatId, new Pendiente(p.interpretacion(), p.idCaptura(), true));
            return;
        }
        if (cuotaAgotada(chatId, idUsuario)) {
            return; // la interpretación anterior sigue pendiente
        }
        String previo = "Interpretación previa: " + gson.toJson(p.interpretacion()) + "\nAplica la corrección del usuario.";
        GeminiClient.Resultado r = consultarIA(chatId, contexto(idUsuario) + "\n" + previo, texto, null, null);
        if (r == null) {
            return;
        }
        resolverCaptura(p.idCaptura(), "Corregida");
        int id = guardarCaptura(idUsuario, TipoEntrada.Texto, null, texto, r.interpretacion(), Procesador.IA,
                r.tokensEntrada(), r.tokensSalida());
        mostrar(chatId, new Pendiente(r.interpretacion(), id, true));
    }

    /** Intenta primero el parser local (0 tokens); si no aplica, usa la IA. Guarda la captura. */
    private Pendiente interpretar(long chatId, int idUsuario, JsonObject mensaje, String texto) throws Exception {
        boolean tieneFoto = mensaje.has("photo");
        boolean tieneVoz = mensaje.has("voice");
        if (!tieneFoto && !tieneVoz) {
            Optional<Interpretacion> local = parser.interpretar(texto, LocalDate.now());
            if (local.isPresent()) {
                int id = guardarCaptura(idUsuario, TipoEntrada.Texto, null, texto, local.get(), Procesador.Local, 0, 0);
                return new Pendiente(local.get(), id, false);
            }
            if (texto.isEmpty()) {
                responder(chatId, "Envíame texto, una foto o una nota de voz.");
                return null;
            }
            GeminiClient.Resultado r = cuotaAgotada(chatId, idUsuario) ? null
                    : consultarIA(chatId, contexto(idUsuario), texto, null, null);
            if (r == null) {
                return null;
            }
            int id = guardarCaptura(idUsuario, TipoEntrada.Texto, null, texto, r.interpretacion(), Procesador.IA,
                    r.tokensEntrada(), r.tokensSalida());
            return new Pendiente(r.interpretacion(), id, false);
        }
        return interpretarArchivo(chatId, idUsuario, mensaje, texto, tieneFoto);
    }

    /**
     * Foto o nota de voz. Si el mismo archivo ya se interpretó (y no se rechazó), se reutiliza
     * sin descargarlo ni gastar tokens (caché por file_unique_id). Si no, va a la IA.
     */
    private Pendiente interpretarArchivo(long chatId, int idUsuario, JsonObject mensaje, String texto, boolean esFoto)
            throws Exception {
        JsonObject archivoTg = esFoto ? TelegramApi.elegirFoto(mensaje.getAsJsonArray("photo"), maxLadoFoto)
                : mensaje.getAsJsonObject("voice");
        if (!esFoto && archivoTg.get("duration").getAsInt() > maxSegundosVoz) {
            responder(chatId, "La nota de voz es muy larga. Envía una de máximo " + maxSegundosVoz + " segundos.");
            return null;
        }
        TipoEntrada tipo = esFoto ? TipoEntrada.Imagen : TipoEntrada.Voz;
        String unicoId = archivoTg.has("file_unique_id") ? archivoTg.get("file_unique_id").getAsString() : null;
        Pendiente deCache = desdeCache(idUsuario, tipo, unicoId, texto);
        if (deCache != null || cuotaAgotada(chatId, idUsuario)) {
            return deCache;
        }
        byte[] archivo = telegram.descargarArchivo(archivoTg.get("file_id").getAsString());
        String mime = esFoto ? "image/jpeg"
                : archivoTg.has("mime_type") ? archivoTg.get("mime_type").getAsString() : "audio/ogg";
        GeminiClient.Resultado r = consultarIA(chatId, contexto(idUsuario), texto, archivo, mime);
        if (r == null) {
            return null;
        }
        int id = guardarCaptura(idUsuario, tipo, unicoId, texto, r.interpretacion(), Procesador.IA,
                r.tokensEntrada(), r.tokensSalida());
        return new Pendiente(r.interpretacion(), id, false);
    }

    /** Reutiliza la interpretación de un archivo ya visto con el mismo texto acompañante, o null. */
    private Pendiente desdeCache(int idUsuario, TipoEntrada tipo, String unicoId, String texto) throws SQLException {
        if (unicoId == null) {
            return null;
        }
        CapturaBot previa = capturaDAO.buscarPorArchivo(idUsuario, unicoId);
        String textoActual = texto.isEmpty() ? null : texto;
        if (previa == null || !Objects.equals(previa.getTextoUsuario(), textoActual)) {
            return null; // archivo nuevo, o con otra indicación ("solo CB102"): se vuelve a interpretar
        }
        Interpretacion i = gson.fromJson(previa.getJsonInterpretado(), Interpretacion.class);
        System.out.println("[CACHÉ] " + tipo + " reutilizada: 0 tokens");
        return new Pendiente(i, guardarCaptura(idUsuario, tipo, unicoId, texto, i, Procesador.Cache, 0, 0), false);
    }

    /** Si el usuario ya usó hoy su cuota de llamadas a la IA, se lo explica y devuelve true. */
    private boolean cuotaAgotada(long chatId, int idUsuario) throws SQLException {
        if (capturaDAO.contarLlamadasIAHoy(idUsuario) < cuotaDiariaIA) {
            return false;
        }
        responder(chatId, "Hoy ya usaste tus " + cuotaDiariaIA + " consultas con IA; mañana se renuevan. "
                + "Mientras tanto entiendo los mensajes simples (escribe /ayuda) y puedes registrar en la app.");
        return true;
    }

    /** Llama a la IA. Si falla (red, archivo ilegible, respuesta vacía), avisa al usuario y devuelve null. */
    private GeminiClient.Resultado consultarIA(long chatId, String contexto, String texto, byte[] archivo, String mime)
            throws InterruptedException {
        try {
            return gemini().interpretar(contexto, texto, archivo, mime);
        } catch (GeminiClient.RespuestaIncompletaException ex) {
            ex.printStackTrace();
            responder(chatId, "Hay demasiados datos para leerlos de una vez. Envíame una parte (por ejemplo, "
                    + "una foto de dos o tres días) o dime qué cursos tomar, por ejemplo \"solo CIB02 y EE588\".");
            return null;
        } catch (IOException | RuntimeException ex) {
            ex.printStackTrace(); // detalle en consola, no en el chat
            String queArchivo = mime == null ? null : mime.startsWith("image") ? "la foto" : "la nota de voz";
            responder(chatId, queArchivo == null
                    ? "No pude consultar a la IA en este momento. Intenta en unos minutos o usa un formato simple (escribe /ayuda)."
                    : "No pude leer " + queArchivo + ". Prueba con una imagen más nítida y con buena luz, "
                    + "o un audio con menos ruido. También puedes escribírmelo.");
            return null;
        }
    }

    /** Contexto mínimo para la IA: la fecha y los nombres de las categorías del usuario (nunca montos). */
    private String contexto(int idUsuario) throws SQLException {
        return PromptsIA.contexto(LocalDate.now(), categoriaDAO.nombres(idUsuario));
    }

    /** Guarda la captura en estado Pendiente. Si falla, el bot sigue funcionando (devuelve 0). */
    private int guardarCaptura(int idUsuario, TipoEntrada tipo, String archivoUnicoId, String texto,
                               Interpretacion interpretacion, Procesador procesador, int tokensEntrada, int tokensSalida) {
        try {
            return capturaDAO.registrar(new CapturaBot(idUsuario, tipo, archivoUnicoId, texto.isEmpty() ? null : texto,
                    gson.toJson(interpretacion), procesador, tokensEntrada, tokensSalida));
        } catch (SQLException | IllegalArgumentException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    private void resolverCaptura(int idCaptura, String estado) {
        if (idCaptura == 0) {
            return;
        }
        try {
            capturaDAO.resolver(idCaptura, estado);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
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
