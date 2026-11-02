package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Usuario;
import edu.uni.studentsync.seguridad.Seguridad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acceso a la tabla Usuario. Solo consultas parametrizadas (PreparedStatement).
 * La conexión es compartida (ConexionBD), por eso no se cierra aquí.
 */
public class UsuarioDAO {

    /**
     * Verifica las credenciales. Devuelve el usuario o null si no coinciden,
     * sin indicar cuál de los dos datos falló.
     */
    public Usuario autenticar(String usuario, char[] clave) throws SQLException {
        String sql = "SELECT idUsuario, usuario, nombres, email, claveHash, sal "
                + "FROM Usuario WHERE usuario = ? AND activo = 1";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && Seguridad.verificarClave(clave, rs.getString("sal"), rs.getString("claveHash"))) {
                    return new Usuario(rs.getInt("idUsuario"), rs.getString("usuario"),
                            rs.getString("nombres"), rs.getString("email"));
                }
            }
        }
        return null;
    }

    /** Registra un usuario nuevo y devuelve su id generado. */
    public int registrar(String usuario, String nombres, String email, char[] clave) throws SQLException {
        String sal = Seguridad.generarSal();
        String hash = Seguridad.hashClave(clave, sal);
        String sql = "INSERT INTO Usuario (usuario, nombres, email, claveHash, sal) VALUES (?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario);
            ps.setString(2, nombres);
            ps.setString(3, email);
            ps.setString(4, hash);
            ps.setString(5, sal);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Indica si el nombre de usuario o el correo ya están registrados (activos o no),
     * para avisarlo en el Registro antes de chocar con las restricciones UNIQUE.
     */
    public boolean existe(String usuario, String email) throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM Usuario WHERE usuario = ? OR email = ?) "
                + "THEN 1 ELSE 0 END";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) == 1;
            }
        }
    }
}
