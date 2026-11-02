package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Evento;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Origen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la tabla Actividad. Una sola tabla guarda las tres subclases:
 * la columna tipo indica si la fila es Clase, Examen o Evento.
 */
public class ActividadDAO {

    private static final String COLUMNAS = "idActividad, idUsuario, idCategoria, idRecurrencia, tipo, titulo, curso, "
            + "lugar, docente, pesoPorcentaje, inicio, fin, recordatorioMin, origen";

    /** Inserta la actividad y devuelve su id generado. */
    public int registrar(Actividad a) throws SQLException {
        String sql = "INSERT INTO Actividad (idUsuario, idCategoria, idRecurrencia, tipo, titulo, curso, lugar, docente, "
                + "pesoPorcentaje, inicio, fin, recordatorioMin, origen) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
                + "docente = ?, pesoPorcentaje = ?, inicio = ?, fin = ?, recordatorioMin = ?, origen = ? "
                + "WHERE idActividad = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, a, 1);
            ps.setInt(13, a.getIdActividad());
            ps.setInt(14, a.getIdUsuario());
            ps.executeUpdate();
        }
    }

    /** Elimina la actividad del usuario. */
    public void eliminar(int idUsuario, int idActividad) throws SQLException {
        String sql = "DELETE FROM Actividad WHERE idActividad = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Actividades del usuario que se cruzan con el rango [desde, hasta), ordenadas por inicio. */
    public List<Actividad> listarEntre(int idUsuario, LocalDateTime desde, LocalDateTime hasta) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM Actividad WHERE idUsuario = ? AND inicio < ? AND fin > ? ORDER BY inicio";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            ps.setTimestamp(3, Timestamp.valueOf(desde));
            try (ResultSet rs = ps.executeQuery()) {
                List<Actividad> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs));
                }
                return lista;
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
