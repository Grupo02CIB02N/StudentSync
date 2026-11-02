package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Evento;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Origen;
import edu.uni.studentsync.modelo.Recurrencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Acceso a la tabla Actividad. Una sola tabla guarda las tres subclases:
 * la columna tipo indica si la fila es Clase, Examen o Evento.
 */
public class ActividadDAO {

    /** Máximo de recordatorioMin (CHECK de la tabla: una semana). */
    private static final int MAX_RECORDATORIO_MIN = 10080;
    /** Columnas fijas de la tabla (constante del código, nunca texto del usuario). */
    private static final String COLUMNAS = "a.idActividad, a.idUsuario, a.idCategoria, a.idRecurrencia, a.tipo, a.titulo, "
            + "a.curso, a.lugar, a.docente, a.pesoPorcentaje, a.inicio, a.fin, a.recordatorioMin, a.origen, a.color";

    /** Inserta la actividad y devuelve su id generado. */
    public int registrar(Actividad a) throws SQLException {
        String sql = "INSERT INTO Actividad (idUsuario, idCategoria, idRecurrencia, tipo, titulo, curso, lugar, docente, "
                + "pesoPorcentaje, inicio, fin, recordatorioMin, origen, color) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getIdUsuario());
            asignarDatos(ps, a, 2);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                a.setIdActividad(id);
                return id;
            }
        }
    }

    /** Actualiza todos los datos de la actividad (solo si pertenece al usuario). */
    public void actualizar(Actividad a) throws SQLException {
        String sql = "UPDATE Actividad SET idCategoria = ?, idRecurrencia = ?, tipo = ?, titulo = ?, curso = ?, lugar = ?, "
                + "docente = ?, pesoPorcentaje = ?, inicio = ?, fin = ?, recordatorioMin = ?, origen = ?, color = ? "
                + "WHERE idActividad = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, a, 1);
            ps.setInt(14, a.getIdActividad());
            ps.setInt(15, a.getIdUsuario());
            ps.executeUpdate();
        }
    }

    /**
     * Registra una actividad que se repite: inserta la Recurrencia y la Actividad
     * en una sola transacción (si una falla, no queda ninguna). Devuelve el id de la actividad.
     */
    public int registrarConRecurrencia(Actividad a, Recurrencia r) throws SQLException {
        return ConexionBD.enTransaccion(con -> {
            a.setIdRecurrencia(new RecurrenciaDAO().registrar(r));
            return registrar(a);
        });
    }

    /**
     * Actualiza una actividad y su repetición en una transacción (editar desde Horarios):
     * con r = null la actividad deja de repetirse; con r se guarda un patrón nuevo.
     * El patrón anterior se borra si ya nadie lo usa.
     */
    public void actualizarConRecurrencia(Actividad a, Recurrencia r) throws SQLException {
        ConexionBD.enTransaccion(con -> {
            Actividad guardada = buscar(a.getIdUsuario(), a.getIdActividad());
            if (guardada == null) {
                throw new IllegalArgumentException("La actividad ya no existe.");
            }
            a.setIdRecurrencia(r == null ? null : new RecurrenciaDAO().registrar(r));
            actualizar(a);
            if (guardada.esRecurrente()) {
                new RecurrenciaDAO().eliminarSiNoSeUsa(guardada.getIdRecurrencia());
            }
            return null;
        });
    }

    /** Elimina la actividad del usuario (y su patrón de repetición, si tenía uno), en transacción. */
    public void eliminar(int idUsuario, int idActividad) throws SQLException {
        ConexionBD.enTransaccion(con -> {
            Actividad a = buscar(idUsuario, idActividad);
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM Actividad WHERE idActividad = ? AND idUsuario = ?")) {
                ps.setInt(1, idActividad);
                ps.setInt(2, idUsuario);
                ps.executeUpdate();
            }
            if (a != null && a.esRecurrente()) {
                new RecurrenciaDAO().eliminarSiNoSeUsa(a.getIdRecurrencia());
            }
            return null;
        });
    }

    /** La actividad tal como está guardada (para una serie, su primera ocurrencia), o null. */
    public Actividad buscar(int idUsuario, int idActividad) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM Actividad a WHERE a.idActividad = ? AND a.idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    /**
     * Actividades del usuario que se cruzan con el rango [desde, hasta), ordenadas por inicio.
     * Las recurrentes aparecen una vez por cada ocurrencia dentro del rango.
     */
    public List<Actividad> listarEntre(int idUsuario, LocalDateTime desde, LocalDateTime hasta) throws SQLException {
        String sql = "SELECT " + COLUMNAS + ", r.frecuencia, r.intervalo, r.diasSemana, r.fechaFin "
                + "FROM Actividad a LEFT JOIN Recurrencia r ON r.idRecurrencia = a.idRecurrencia "
                + "WHERE a.idUsuario = ? AND a.inicio < ? AND ((a.idRecurrencia IS NULL AND a.fin > ?) "
                + "OR (a.idRecurrencia IS NOT NULL AND (r.fechaFin IS NULL OR r.fechaFin >= ?)))";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            ps.setTimestamp(3, Timestamp.valueOf(desde));
            ps.setDate(4, Date.valueOf(desde.toLocalDate()));
            try (ResultSet rs = ps.executeQuery()) {
                List<Actividad> lista = new ArrayList<>();
                while (rs.next()) {
                    agregarOcurrencias(lista, leer(rs), rs, desde, hasta);
                }
                lista.sort(Comparator.comparing(Actividad::getInicio));
                return lista;
            }
        }
    }

    /**
     * Ocurrencias de todos los usuarios cuyo aviso (inicio − recordatorioMin) cae en [desde, hasta).
     * Lo usa el servicio de recordatorios del bot; cada actividad trae su idUsuario.
     */
    public List<Actividad> conRecordatorioEntre(LocalDateTime desde, LocalDateTime hasta) throws SQLException {
        LocalDateTime ultimoInicio = hasta.plusMinutes(MAX_RECORDATORIO_MIN); // se puede avisar hasta una semana antes
        String sql = "SELECT " + COLUMNAS + ", r.frecuencia, r.intervalo, r.diasSemana, r.fechaFin "
                + "FROM Actividad a LEFT JOIN Recurrencia r ON r.idRecurrencia = a.idRecurrencia "
                + "WHERE a.recordatorioMin IS NOT NULL AND a.inicio < ? AND ((a.idRecurrencia IS NULL AND a.inicio >= ?) "
                + "OR (a.idRecurrencia IS NOT NULL AND (r.fechaFin IS NULL OR r.fechaFin >= ?)))";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(ultimoInicio));
            ps.setTimestamp(2, Timestamp.valueOf(desde));
            ps.setDate(3, Date.valueOf(desde.toLocalDate()));
            try (ResultSet rs = ps.executeQuery()) {
                List<Actividad> candidatas = new ArrayList<>();
                while (rs.next()) {
                    agregarOcurrencias(candidatas, leer(rs), rs, desde, ultimoInicio);
                }
                return candidatas.stream().filter(a -> {
                    LocalDateTime aviso = a.getInicio().minusMinutes(a.getRecordatorioMin());
                    return !aviso.isBefore(desde) && aviso.isBefore(hasta);
                }).sorted(Comparator.comparing(Actividad::getInicio)).toList();
            }
        }
    }

    /** Agrega la actividad, o cada una de sus ocurrencias si es recurrente, que cae en el rango. */
    private void agregarOcurrencias(List<Actividad> lista, Actividad a, ResultSet rs,
                                    LocalDateTime desde, LocalDateTime hasta) throws SQLException {
        if (!a.esRecurrente()) {
            lista.add(a);
            return;
        }
        Recurrencia r = RecurrenciaDAO.leer(rs);
        // se empieza un día antes por si una ocurrencia cruza la medianoche
        for (LocalDate fecha : r.fechasEntre(a.getInicio().toLocalDate(), desde.toLocalDate().minusDays(1), hasta.toLocalDate())) {
            Actividad ocurrencia = a.ocurrenciaEn(fecha);
            if (ocurrencia.getInicio().isBefore(hasta) && ocurrencia.getFin().isAfter(desde)) {
                lista.add(ocurrencia);
            }
        }
    }

    /** Asigna los 12 parámetros comunes a INSERT y UPDATE, empezando en la posición indicada. */
    private void asignarDatos(PreparedStatement ps, Actividad a, int i) throws SQLException {
        String curso = a instanceof Clase c ? c.getCurso() : a instanceof Examen e ? e.getCurso() : null;
        String lugar = a instanceof Clase c ? c.getAula() : a instanceof Examen e ? e.getLugar()
                : a instanceof Evento ev ? ev.getLugar() : null;
        setEntero(ps, i, a.getIdCategoria());
        setEntero(ps, i + 1, a.getIdRecurrencia());
        ps.setString(i + 2, a.getTipo());
        ps.setString(i + 3, a.getTitulo());
        ps.setString(i + 4, curso);
        ps.setString(i + 5, lugar);
        ps.setString(i + 6, a instanceof Clase c ? c.getDocente() : null);
        setEntero(ps, i + 7, a instanceof Examen e ? e.getPesoPorcentaje() : null);
        ps.setTimestamp(i + 8, Timestamp.valueOf(a.getInicio()));
        ps.setTimestamp(i + 9, Timestamp.valueOf(a.getFin()));
        setEntero(ps, i + 10, a.getRecordatorioMin());
        ps.setString(i + 11, a.getOrigen().name());
        ps.setString(i + 12, a.getColor());
    }

    /** Crea la subclase que corresponde a la columna tipo. */
    static Actividad leer(ResultSet rs) throws SQLException {
        int idUsuario = rs.getInt("idUsuario");
        String titulo = rs.getString("titulo");
        LocalDateTime inicio = rs.getTimestamp("inicio").toLocalDateTime();
        LocalDateTime fin = rs.getTimestamp("fin").toLocalDateTime();
        Actividad a = switch (rs.getString("tipo")) {
            case "Clase" -> {
                Clase c = new Clase(idUsuario, titulo, inicio, fin, rs.getString("lugar"), rs.getString("docente"));
                c.setCurso(rs.getString("curso"));
                yield c;
            }
            case "Examen" -> {
                Examen e = new Examen(idUsuario, titulo, rs.getString("curso"), inicio, fin);
                e.setLugar(rs.getString("lugar"));
                e.setPesoPorcentaje(getEntero(rs, "pesoPorcentaje"));
                yield e;
            }
            default -> new Evento(idUsuario, titulo, inicio, fin, rs.getString("lugar"));
        };
        a.setIdActividad(rs.getInt("idActividad"));
        a.setIdCategoria(getEntero(rs, "idCategoria"));
        a.setIdRecurrencia(getEntero(rs, "idRecurrencia"));
        a.setRecordatorioMin(getEntero(rs, "recordatorioMin"));
        a.setOrigen(Origen.valueOf(rs.getString("origen")));
        a.setColor(rs.getString("color"));
        return a;
    }

    private static void setEntero(PreparedStatement ps, int i, Integer valor) throws SQLException {
        if (valor == null) {
            ps.setNull(i, Types.INTEGER);
        } else {
            ps.setInt(i, valor);
        }
    }

    private static Integer getEntero(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }
}
