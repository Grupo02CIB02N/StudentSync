package edu.uni.studentsync.datos;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Vinculación entre una cuenta de StudentSync y un chat de Telegram.
 * La app genera un código de un solo uso; el usuario lo envía al bot con /vincular CODIGO.
 */
public class VinculoTelegramDAO {

    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int MINUTOS_VIGENCIA = 10;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Genera (o regenera) el código de vinculación del usuario, válido 10 minutos. */
    public String generarCodigo(int idUsuario) throws SQLException {
        StringBuilder codigo = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            codigo.append(CARACTERES.charAt(ALEATORIO.nextInt(CARACTERES.length())));
        }
        String sql = "MERGE VinculoTelegram AS v USING (SELECT ? AS idUsuario) AS s ON v.idUsuario = s.idUsuario "
                + "WHEN MATCHED THEN UPDATE SET codigo = ?, codigoExpira = ? "
                + "WHEN NOT MATCHED THEN INSERT (idUsuario, codigo, codigoExpira) VALUES (?, ?, ?);";
        Timestamp expira = Timestamp.valueOf(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, codigo.toString());
            ps.setTimestamp(3, expira);
            ps.setInt(4, idUsuario);
            ps.setString(5, codigo.toString());
            ps.setTimestamp(6, expira);
            ps.executeUpdate();
        }
        return codigo.toString();
    }

    /** Asocia el chat al usuario dueño del código vigente. Devuelve true si se vinculó. */
    public boolean vincular(String codigo, long chatId) throws SQLException {
        String sql = "UPDATE VinculoTelegram SET chatId = ?, codigo = NULL, codigoExpira = NULL, "
                + "fechaVinculo = SYSDATETIME() WHERE codigo = ? AND codigoExpira > SYSDATETIME()";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, chatId);
            ps.setString(2, codigo.trim().toUpperCase());
            return ps.executeUpdate() == 1;
        }
    }

    /** Devuelve el id del usuario vinculado al chat, o null si el chat no está vinculado. */
    public Integer buscarUsuarioPorChat(long chatId) throws SQLException {
        String sql = "SELECT idUsuario FROM VinculoTelegram WHERE chatId = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, chatId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    /** Devuelve el chat vinculado al usuario (para recordatorios), o null si aún no se vinculó. */
    public Long buscarChatPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT chatId FROM VinculoTelegram WHERE idUsuario = ? AND chatId IS NOT NULL";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }
}
