package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla Categoria: categorías de actividades y de finanzas de cada usuario. */
public class CategoriaDAO {

    /** Categorías del usuario en el ámbito indicado, ordenadas por nombre. */
    public List<Categoria> listar(int idUsuario, Categoria.Ambito ambito) throws SQLException {
        String sql = "SELECT idCategoria, idUsuario, nombre, ambito, color FROM Categoria "
                + "WHERE idUsuario = ? AND ambito = ? ORDER BY nombre";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, ambito.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<Categoria> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Categoria(rs.getInt("idCategoria"), rs.getInt("idUsuario"), rs.getString("nombre"),
                            Categoria.Ambito.valueOf(rs.getString("ambito")), rs.getString("color")));
                }
                return lista;
            }
        }
    }

    /** Inserta la categoría y devuelve su id generado. El color por defecto es #4A6FA5. */
    public int registrar(Categoria c) throws SQLException {
        String sql = "INSERT INTO Categoria (idUsuario, nombre, ambito, color) VALUES (?, ?, ?, COALESCE(?, '#4A6FA5'))";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getIdUsuario());
            ps.setString(2, c.getNombre().trim());
            ps.setString(3, c.getAmbito().name());
            ps.setString(4, c.getColor());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Nombres de todas las categorías del usuario (contexto corto para la IA). */
    public List<String> nombres(int idUsuario) throws SQLException {
        String sql = "SELECT DISTINCT nombre FROM Categoria WHERE idUsuario = ? ORDER BY nombre";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(rs.getString(1));
                }
                return lista;
            }
        }
    }

    /** Id de la categoría con ese nombre (sin distinguir mayúsculas), o null si no existe. */
    public Integer buscarIdPorNombre(int idUsuario, Categoria.Ambito ambito, String nombre) throws SQLException {
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        String sql = "SELECT idCategoria FROM Categoria WHERE idUsuario = ? AND ambito = ? AND LOWER(nombre) = LOWER(?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, ambito.name());
            ps.setString(3, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }
}
