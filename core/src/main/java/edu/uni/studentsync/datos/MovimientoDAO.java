package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Movimiento;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.YearMonth;

/**
 * Acceso a la tabla Movimiento. Sirve de ejemplo de referencia para los demás DAO
 * (ActividadDAO, TareaDAO, CategoriaDAO...).
 */
public class MovimientoDAO {

    /** Inserta un ingreso o gasto y devuelve su id generado. */
    public int registrar(Movimiento m) throws SQLException {
        String sql = "INSERT INTO Movimiento (idUsuario, idCategoria, tipo, monto, fecha, descripcion, metodoPago, origen) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getIdUsuario());
            if (m.getIdCategoria() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, m.getIdCategoria());
            }
            ps.setString(3, m.getTipo());
            ps.setBigDecimal(4, m.getMonto());
            ps.setDate(5, Date.valueOf(m.getFecha()));
            ps.setString(6, m.getDescripcion());
            ps.setString(7, m instanceof Gasto g ? g.getMetodoPago() : null);
            ps.setString(8, m.getOrigen().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                m.setIdMovimiento(id);
                return id;
            }
        }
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
