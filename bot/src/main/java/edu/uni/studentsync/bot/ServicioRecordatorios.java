package edu.uni.studentsync.bot;

import edu.uni.studentsync.bot.telegram.TelegramApi;
import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.VinculoTelegramDAO;
import edu.uni.studentsync.modelo.Actividad;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Envía por Telegram los recordatorios de las actividades (HU-12). Cada minuto revisa los avisos
 * que caen desde la última revisión y recuerda los enviados para no repetirlos.
 */
public class ServicioRecordatorios {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM");

    private final TelegramApi telegram;
    private final ActividadDAO actividadDAO = new ActividadDAO();
    private final VinculoTelegramDAO vinculoDAO = new VinculoTelegramDAO();
    private final ScheduledExecutorService reloj = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread hilo = new Thread(r, "recordatorios");
        hilo.setDaemon(true); // no impide cerrar el bot
        return hilo;
    });
    /** Ocurrencias ya avisadas (clave → momento del aviso), para no enviar dos veces la misma. */
    private final Map<String, LocalDateTime> enviados = new HashMap<>();
    private LocalDateTime ultimaRevision = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

    public ServicioRecordatorios(TelegramApi telegram) {
        this.telegram = telegram;
    }

    /** Programa la revisión cada minuto. */
    public void iniciar() {
        reloj.scheduleAtFixedRate(this::revisarSeguro, 0, 1, TimeUnit.MINUTES);
    }

    /** Un error nunca detiene el servicio: se registra y se reintenta en el siguiente minuto. */
    private void revisarSeguro() {
        try {
            LocalDateTime hasta = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).plusMinutes(1);
            for (Actividad a : nuevas(actividadDAO.conRecordatorioEntre(ultimaRevision, hasta), hasta)) {
                Long chatId = vinculoDAO.buscarChatPorUsuario(a.getIdUsuario());
                if (chatId != null) {
                    telegram.enviarMensaje(chatId, mensaje(a, LocalDateTime.now()));
                }
            }
            ultimaRevision = hasta;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            ex.printStackTrace(); // detalle en consola; el usuario no ve errores del servicio
        }
    }

    /** Devuelve solo las ocurrencias aún no avisadas y las marca como avisadas. Olvida las de hace más de un día. */
    List<Actividad> nuevas(List<Actividad> candidatas, LocalDateTime ahora) {
        enviados.values().removeIf(aviso -> aviso.isBefore(ahora.minusDays(1)));
        List<Actividad> nuevas = new ArrayList<>();
        for (Actividad a : candidatas) {
            String clave = a.getIdActividad() + "@" + a.getInicio();
            if (enviados.putIfAbsent(clave, ahora) == null) {
                nuevas.add(a);
            }
        }
        return nuevas;
    }

    /** Texto del aviso, por ejemplo "⏰ En 30 min: Examen · Parcial (08:00–10:00 · hoy)". */
    static String mensaje(Actividad a, LocalDateTime ahora) {
        long minutos = Math.max(0, Duration.between(ahora, a.getInicio()).toMinutes());
        String cuando = minutos >= 1440 ? "En " + (minutos + 1) / 1440 + " día(s)"
                : minutos >= 60 ? "En " + Math.round(minutos / 60.0) + " h" : "En " + minutos + " min";
        String dia = a.getInicio().toLocalDate().equals(ahora.toLocalDate()) ? "hoy"
                : a.getInicio().toLocalDate().equals(ahora.toLocalDate().plusDays(1)) ? "mañana"
                : a.getInicio().format(FORMATO_DIA);
        return "⏰ " + cuando + ": " + a.getTipo() + " · " + a.getTitulo() + " ("
                + a.getInicio().format(FORMATO_HORA) + "–" + a.getFin().format(FORMATO_HORA) + " · " + dia + ")";
    }
}
