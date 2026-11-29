package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Origen;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a la tabla Movimiento. Sirve de ejemplo de referencia para los demás DAO
 * (ActividadDAO, TareaDAO, CategoriaDAO...).
 */
public class MovimientoDAO {

    /** Columnas fijas de la tabla Movimiento. */
    private static final String COLUMNAS = "idMovimiento, idCategoria, tipo, monto, fecha, descripcion, metodoPago, origen";

    /** Inserta un ingreso o gasto y devuelve su id generado. */
    public int registrar(Movimiento m) throws SQLException {
        String sql = "INSERT INTO Movimiento (idUsuario, idCategoria, tipo, monto, fecha, descripcion, metodoPago, origen) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getIdUsuario());
            asignarDatos(ps, m, 2);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                m.setIdMovimiento(id);
                return id;
            }
        }
    }

    /** Actualiza los datos del movimiento (solo si pertenece al usuario). */
    public boolean actualizar(Movimiento m) throws SQLException {
        String sql = "UPDATE Movimiento SET idCategoria = ?, tipo = ?, monto = ?, fecha = ?, "
                + "descripcion = ?, metodoPago = ?, origen = ? "
                + "WHERE idMovimiento = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, m, 1);
            ps.setInt(8, m.getIdMovimiento());
            ps.setInt(9, m.getIdUsuario());
            return ps.executeUpdate() == 1;
        }
    }

    /** Devuelve el movimiento del usuario o null si no existe o pertenece a otro. */
    public Movimiento buscar(int idUsuario, int idMovimiento) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM Movimiento WHERE idMovimiento = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMovimiento);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs, idUsuario) : null;
            }
        }
    }

    /** Movimientos del usuario en el mes indicado, del más reciente al más antiguo. */
    public List<Movimiento> listarDelMes(int idUsuario, YearMonth mes) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " "
                + "FROM Movimiento WHERE idUsuario = ? AND fecha >= ? AND fecha < ? ORDER BY fecha DESC, idMovimiento DESC";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(mes.atDay(1)));
            ps.setDate(3, Date.valueOf(mes.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                List<Movimiento> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs, idUsuario));
                }
                return lista;
            }
        }
    }

    /** Total gastado por categoría en el mes, de mayor a menor ("Sin categoría" para los gastos sin una). */
    public Map<String, BigDecimal> gastoPorCategoria(int idUsuario, YearMonth mes) throws SQLException {
        String sql = "SELECT COALESCE(c.nombre, N'Sin categoría') AS categoria, SUM(m.monto) AS total "
                + "FROM Movimiento m LEFT JOIN Categoria c ON c.idCategoria = m.idCategoria "
                + "WHERE m.idUsuario = ? AND m.tipo = 'Gasto' AND m.fecha >= ? AND m.fecha < ? "
                + "GROUP BY COALESCE(c.nombre, N'Sin categoría') ORDER BY total DESC";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(mes.atDay(1)));
            ps.setDate(3, Date.valueOf(mes.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, BigDecimal> totales = new LinkedHashMap<>();
                while (rs.next()) {
                    totales.put(rs.getString("categoria"), rs.getBigDecimal("total"));
                }
                return totales;
            }
        }
    }

    /** Elimina el movimiento del usuario. */
    public void eliminar(int idUsuario, int idMovimiento) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Movimiento WHERE idMovimiento = ? AND idUsuario = ?")) {
            ps.setInt(1, idMovimiento);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private static void asignarDatos(PreparedStatement ps, Movimiento m, int inicio) throws SQLException {
        if (m.getIdCategoria() == null) {
            ps.setNull(inicio, Types.INTEGER);
        } else {
            ps.setInt(inicio, m.getIdCategoria());
        }
        ps.setString(inicio + 1, m.getTipo());
        ps.setBigDecimal(inicio + 2, m.getMonto());
        ps.setDate(inicio + 3, Date.valueOf(m.getFecha()));
        ps.setString(inicio + 4, m.getDescripcion());
        ps.setString(inicio + 5, m instanceof Gasto g ? g.getMetodoPago() : null);
        ps.setString(inicio + 6, m.getOrigen().name());
    }

    private static Movimiento leer(ResultSet rs, int idUsuario) throws SQLException {
        Movimiento m = "Ingreso".equals(rs.getString("tipo"))
                ? new Ingreso(idUsuario, rs.getBigDecimal("monto"), rs.getDate("fecha").toLocalDate(), rs.getString("descripcion"))
                : new Gasto(idUsuario, rs.getBigDecimal("monto"), rs.getDate("fecha").toLocalDate(),
                        rs.getString("descripcion"), rs.getString("metodoPago"));
        m.setIdMovimiento(rs.getInt("idMovimiento"));
        int idCategoria = rs.getInt("idCategoria");
        m.setIdCategoria(rs.wasNull() ? null : idCategoria);
        m.setOrigen(Origen.valueOf(rs.getString("origen")));
        return m;
    }

    /** Ingresos menos gastos del usuario en el mes indicado. */
    public BigDecimal balanceDelMes(int idUsuario, YearMonth mes) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN tipo = 'Ingreso' THEN monto ELSE -monto END), 0) "
                + "FROM Movimiento WHERE idUsuario = ? AND fecha >= ? AND fecha < ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(mes.atDay(1)));
            ps.setDate(3, Date.valueOf(mes.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }
}
