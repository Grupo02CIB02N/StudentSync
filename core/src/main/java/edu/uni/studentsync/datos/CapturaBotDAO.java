package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.CapturaBot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acceso a la tabla CapturaBot: historial de lo que interpretó el bot y su costo en tokens.
 * El bot registra cada interpretación como Pendiente y la resuelve tras el sí/no del usuario.
 */
public class CapturaBotDAO {

    /** Guarda la captura en estado Pendiente y devuelve su id generado. */
    public int registrar(CapturaBot c) throws SQLException {
        String sql = "INSERT INTO CapturaBot (idUsuario, tipoEntrada, archivoUnicoId, textoUsuario, "
                + "jsonInterpretado, procesadoPor, tokensEntrada, tokensSalida) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getIdUsuario());
            ps.setString(2, c.getTipoEntrada().name());
            ps.setString(3, c.getArchivoUnicoId());
            ps.setString(4, c.getTextoUsuario());
            ps.setString(5, c.getJsonInterpretado());
            ps.setString(6, c.getProcesadoPor().name());
            ps.setInt(7, c.getTokensEntrada());
            ps.setInt(8, c.getTokensSalida());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                c.setIdCaptura(id);
                return id;
            }
        }
    }

    /**
     * Cierra una captura pendiente con su estado final: Confirmada, Rechazada o Corregida.
     * Una captura ya resuelta no cambia.
     */
    public void resolver(int idCaptura, String estado) throws SQLException {
        CapturaBot.Estado estadoFinal = estadoFinal(estado);
        String sql = "UPDATE CapturaBot SET estado = ?, fechaResolucion = SYSDATETIME() "
                + "WHERE idCaptura = ? AND estado = 'Pendiente'";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estadoFinal.name());
            ps.setInt(2, idCaptura);
            ps.executeUpdate();
        }
    }

    /** Valida el texto del estado antes de ir a la BD. */
    static CapturaBot.Estado estadoFinal(String estado) {
        for (CapturaBot.Estado e : CapturaBot.Estado.values()) {
            if (e != CapturaBot.Estado.Pendiente && e.name().equals(estado)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado final no válido: " + estado);
    }
}
