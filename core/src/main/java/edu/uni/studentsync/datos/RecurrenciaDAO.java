package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Recurrencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/**
 * Acceso a la tabla Recurrencia. No tiene idUsuario propio: se llega a ella siempre
 * a través de una Actividad del usuario.
 */
public class RecurrenciaDAO {

    /** Inserta el patrón de repetición y devuelve su id generado. */
    public int registrar(Recurrencia r) throws SQLException {
        String sql = "INSERT INTO Recurrencia (frecuencia, intervalo, diasSemana, fechaFin) VALUES (?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getFrecuencia().name());
            ps.setInt(2, r.getIntervalo());
            if (r.getDiasSemana() == null) {
                ps.setNull(3, Types.TINYINT);
            } else {
                ps.setInt(3, r.getDiasSemana());
            }
            ps.setDate(4, r.getFechaFin() == null ? null : Date.valueOf(r.getFechaFin()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                r.setIdRecurrencia(id);
                return id;
            }
        }
    }

    /** Recurrencia de una actividad del usuario, o null si la actividad no se repite. */
    public Recurrencia buscarPorActividad(int idUsuario, int idActividad) throws SQLException {
        String sql = "SELECT r.idRecurrencia, r.frecuencia, r.intervalo, r.diasSemana, r.fechaFin FROM Recurrencia r "
                + "JOIN Actividad a ON a.idRecurrencia = r.idRecurrencia WHERE a.idActividad = ? AND a.idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    /** Elimina el patrón si ya ninguna actividad lo usa. */
    public void eliminarSiNoSeUsa(int idRecurrencia) throws SQLException {
        String sql = "DELETE FROM Recurrencia WHERE idRecurrencia = ? "
                + "AND NOT EXISTS (SELECT 1 FROM Actividad WHERE idRecurrencia = ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idRecurrencia);
            ps.setInt(2, idRecurrencia);
            ps.executeUpdate();
        }
    }

    /** Lee las columnas frecuencia, intervalo, diasSemana y fechaFin de la fila actual. */
    static Recurrencia leer(ResultSet rs) throws SQLException {
        int dias = rs.getInt("diasSemana");
        Integer diasSemana = rs.wasNull() ? null : dias;
        Date fin = rs.getDate("fechaFin");
        return new Recurrencia(Recurrencia.Frecuencia.valueOf(rs.getString("frecuencia")), rs.getInt("intervalo"),
                diasSemana, fin == null ? null : fin.toLocalDate());
    }
}
