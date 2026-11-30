package edu.uni.studentsync.bot;

import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.datos.TareaDAO;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Tarea;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Menú del bot y consultas instantáneas (/hoy, /manana, /semana, /tareas, /saldo).
 * Estas consultas leen la BD con los DAO y nunca llaman a la IA (0 tokens).
 */
public class MenuBot {

    /** Comandos que Telegram muestra al escribir "/" (pares comando, descripción). */
    static final List<String[]> COMANDOS = List.of(
            new String[]{"menu", "Ver todas las opciones"},
            new String[]{"hoy", "Agenda de hoy (al instante)"},
            new String[]{"manana", "Agenda de mañana (al instante)"},
            new String[]{"semana", "Agenda de los próximos 7 días (al instante)"},
            new String[]{"tareas", "Tareas pendientes (al instante)"},
            new String[]{"saldo", "Balance del mes (al instante)"},
            new String[]{"ayuda", "Ejemplos de mensajes"},
            new String[]{"vincular", "Vincular tu cuenta: /vincular CODIGO"});

    private static final int MAX_TAREAS = 10;
    private static final Locale PERU = Locale.of("es", "PE");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final DateTimeFormatter DIA_SEMANA = DateTimeFormatter.ofPattern("EEE dd/MM", PERU);

    private final ActividadDAO actividadDAO = new ActividadDAO();
    private final TareaDAO tareaDAO = new TareaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    /**
     * Texto del menú: qué responde al instante y qué usa la IA.
     * Con usadasIA >= 0 indica cuántas consultas con IA quedan hoy.
     */
    static String menu(int usadasIA, int cuotaIA, int maxSegundosVoz) {
        String cuota = usadasIA < 0 ? "" : " · te quedan " + Math.max(0, cuotaIA - usadasIA) + " de " + cuotaIA + " hoy";
        return "📋 Menú de StudentSync\n\n"
                + "⚡ Al instante (sin IA)\n"
                + "/hoy · /manana · /semana — tu agenda\n"
                + "/tareas — tareas pendientes\n"
                + "/saldo — balance del mes\n"
                + "gasto 12.50 almuerzo · ingreso 200 propina\n"
                + "tarea informe para el viernes\n"
                + "sí / no — confirmar lo que te muestro\n"
                + "corrige: hora 10:00 · corrige 2 fin 18:00 · corrige: invierte las horas\n\n"
                + "🤖 Con IA (Gemini)" + cuota + "\n"
                + "📷 Foto de tu horario o cronograma (si es muy grande, envíala por partes)\n"
                + "🎤 Nota de voz (máximo " + maxSegundosVoz + " s)\n"
                + "✍️ Texto libre: \"examen de física el jueves 8am en R1-201\"\n"
                + "✏️ Correcciones con tus palabras\n\n"
                + "/ayuda — más ejemplos";
    }

    /** Responde un comando instantáneo del usuario, o devuelve null si el texto no es uno de ellos. */
    public String responder(String texto, int idUsuario, LocalDateTime ahora) throws SQLException {
        LocalDate hoy = ahora.toLocalDate();
        return switch (comando(texto)) {
            case "/hoy" -> agenda("Hoy", actividadDAO.listarEntre(idUsuario, hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay()));
            case "/manana" -> agenda("Mañana",
                    actividadDAO.listarEntre(idUsuario, hoy.plusDays(1).atStartOfDay(), hoy.plusDays(2).atStartOfDay()));
            case "/semana" -> agendaSemana(hoy,
                    actividadDAO.listarEntre(idUsuario, hoy.atStartOfDay(), hoy.plusDays(7).atStartOfDay()));
            case "/tareas" -> tareas(tareaDAO.listarPendientes(idUsuario), ahora);
            case "/saldo" -> saldo(movimientoDAO.balanceDelMes(idUsuario, YearMonth.from(hoy)), YearMonth.from(hoy));
            default -> null;
        };
    }

    /** Primera palabra en minúsculas, sin "@NombreDelBot" y con "/mañana" igual a "/manana". */
    static String comando(String texto) {
        String primera = texto == null || texto.isBlank() ? "" : texto.trim().split("\\s+")[0].toLowerCase();
        int arroba = primera.indexOf('@');
        return (arroba > 0 ? primera.substring(0, arroba) : primera).replace('ñ', 'n');
    }

    static String agenda(String dia, List<Actividad> actividades) {
        if (actividades.isEmpty()) {
            return dia + " no tienes actividades. 🎉";
        }
        StringBuilder sb = new StringBuilder("📅 " + dia + ":\n");
        agregarActividades(sb, actividades);
        return sb.toString().trim();
    }

    /** Agenda de los próximos 7 días agrupada por día (sin llamar a la IA). */
    static String agendaSemana(LocalDate desde, List<Actividad> actividades) {
        if (actividades.isEmpty()) {
            return "No tienes actividades en los próximos 7 días. 🎉";
        }
        Map<LocalDate, List<Actividad>> porDia = new TreeMap<>();
        for (Actividad a : actividades) {
            porDia.computeIfAbsent(a.getInicio().toLocalDate(), f -> new ArrayList<>()).add(a);
        }
        StringBuilder sb = new StringBuilder("📅 Próximos 7 días:\n");
        for (Map.Entry<LocalDate, List<Actividad>> entrada : porDia.entrySet()) {
            sb.append('\n').append(etiquetaDia(entrada.getKey(), desde)).append(":\n");
            agregarActividades(sb, entrada.getValue());
        }
        return sb.toString().trim();
    }

    private static void agregarActividades(StringBuilder sb, List<Actividad> actividades) {
        for (Actividad a : actividades) {
            sb.append("• ").append(a.getInicio().format(HORA)).append("–").append(a.getFin().format(HORA))
                    .append(" ").append(a.getTipo()).append(" · ").append(a.getTitulo()).append('\n');
        }
    }

    private static String etiquetaDia(LocalDate fecha, LocalDate hoy) {
        String corto = fecha.format(DIA_SEMANA).replace(".", "");
        String capitalizado = Character.toUpperCase(corto.charAt(0)) + corto.substring(1);
        if (fecha.equals(hoy)) {
            return "Hoy (" + capitalizado + ")";
        }
        if (fecha.equals(hoy.plusDays(1))) {
            return "Mañana (" + capitalizado + ")";
        }
        return capitalizado;
    }

    static String tareas(List<Tarea> pendientes, LocalDateTime ahora) {
        if (pendientes.isEmpty()) {
            return "No tienes tareas pendientes. 🎉";
        }
        StringBuilder sb = new StringBuilder("📝 Tareas pendientes:\n");
        pendientes.stream().limit(MAX_TAREAS).forEach(t -> {
            sb.append("• ").append(t.getTitulo());
            if (t.getFechaLimite() != null) {
                sb.append(" — ").append(t.getFechaLimite().format(FECHA)).append(t.estaVencida(ahora) ? " (vencida)" : "");
            }
            sb.append('\n');
        });
        if (pendientes.size() > MAX_TAREAS) {
            sb.append("… y ").append(pendientes.size() - MAX_TAREAS).append(" más en la app.");
        }
        return sb.toString().trim();
    }

    static String saldo(BigDecimal balance, YearMonth mes) {
        String nombreMes = mes.getMonth().getDisplayName(TextStyle.FULL, PERU);
        return "💰 Balance de " + nombreMes + ": S/ " + String.format(Locale.US, "%.2f", balance)
                + (balance.signum() < 0 ? " (gastaste más de lo que ingresó)" : "");
    }
}
