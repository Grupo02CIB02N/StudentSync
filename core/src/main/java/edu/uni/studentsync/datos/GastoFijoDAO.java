package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.GastoFijo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla GastoFijo: compromisos mensuales del usuario. */
public class GastoFijoDAO {

    private static final String COLUMNAS = "idGastoFijo, idCategoria, descripcion, monto, diaPago";

    /** Gastos fijos activos del usuario, ordenados por día de pago. */
    public List<GastoFijo> listar(int idUsuario) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM GastoFijo "
                + "WHERE idUsuario = ? AND activo = 1 ORDER BY diaPago, descripcion";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<GastoFijo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs, idUsuario));
                }
                return lista;
            }
        }
    }

    /** Devuelve el gasto fijo activo del usuario o null si no existe o pertenece a otro. */
    public GastoFijo buscar(int idUsuario, int idGastoFijo) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM GastoFijo WHERE idGastoFijo = ? AND idUsuario = ? AND activo = 1";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idGastoFijo);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs, idUsuario) : null;
            }
        }
    }

    /** Inserta el gasto fijo y devuelve su id generado. */
    public int registrar(GastoFijo g) throws SQLException {
        String sql = "INSERT INTO GastoFijo (idUsuario, idCategoria, descripcion, monto, diaPago) VALUES (?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, g.getIdUsuario());
            if (g.getIdCategoria() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, g.getIdCategoria());
            }
            ps.setString(3, g.getDescripcion());
            ps.setBigDecimal(4, g.getMonto());
            ps.setInt(5, g.getDiaPago());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                g.setIdGastoFijo(id);
                return id;
            }
        }
    }

    /** Actualiza descripción, monto, día de pago y categoría (solo si pertenece al usuario). */
    public boolean actualizar(GastoFijo g) throws SQLException {
        String sql = "UPDATE GastoFijo SET idCategoria = ?, descripcion = ?, monto = ?, diaPago = ? "
                + "WHERE idGastoFijo = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (g.getIdCategoria() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, g.getIdCategoria());
            }
            ps.setString(2, g.getDescripcion());
            ps.setBigDecimal(3, g.getMonto());
            ps.setInt(4, g.getDiaPago());
            ps.setInt(5, g.getIdGastoFijo());
            ps.setInt(6, g.getIdUsuario());
            return ps.executeUpdate() == 1;
        }
    }

    /** Deja de mostrar el gasto fijo sin borrar los pagos que ya lo referencian. */
    public void desactivar(int idUsuario, int idGastoFijo) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement("UPDATE GastoFijo SET activo = 0 WHERE idGastoFijo = ? AND idUsuario = ?")) {
            ps.setInt(1, idGastoFijo);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private static GastoFijo leer(ResultSet rs, int idUsuario) throws SQLException {
        GastoFijo g = new GastoFijo(idUsuario, rs.getString("descripcion"), rs.getBigDecimal("monto"),
                rs.getInt("diaPago"));
        g.setIdGastoFijo(rs.getInt("idGastoFijo"));
        int idCategoria = rs.getInt("idCategoria");
        g.setIdCategoria(rs.wasNull() ? null : idCategoria);
        return g;
    }
}
