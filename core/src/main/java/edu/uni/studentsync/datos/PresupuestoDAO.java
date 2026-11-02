package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Presupuesto;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla Presupuesto: límites mensuales por categoría y lo gastado en ellas. */
public class PresupuestoDAO {

    /** Presupuestos del mes con lo gastado en cada categoría (de mayor a menor % usado). */
    private static final String CON_GASTADO = "SELECT p.idPresupuesto, p.idCategoria, c.nombre, p.montoLimite, "
            + "COALESCE((SELECT SUM(m.monto) FROM Movimiento m WHERE m.idUsuario = p.idUsuario AND m.idCategoria = p.idCategoria "
            + "AND m.tipo = 'Gasto' AND m.fecha >= ? AND m.fecha < ?), 0) AS gastado "
            + "FROM Presupuesto p JOIN Categoria c ON c.idCategoria = p.idCategoria "
            + "WHERE p.idUsuario = ? AND p.anio = ? AND p.mes = ? ";

    /** Inserta el presupuesto o, si ya existe para esa categoría y mes, actualiza el límite. */
    public void guardar(Presupuesto p) throws SQLException {
        String sql = "MERGE Presupuesto AS d USING (SELECT ? AS idUsuario, ? AS idCategoria, ? AS anio, ? AS mes) AS s "
                + "ON d.idUsuario = s.idUsuario AND d.idCategoria = s.idCategoria AND d.anio = s.anio AND d.mes = s.mes "
                + "WHEN MATCHED THEN UPDATE SET montoLimite = ? "
                + "WHEN NOT MATCHED THEN INSERT (idUsuario, idCategoria, anio, mes, montoLimite) "
                + "VALUES (s.idUsuario, s.idCategoria, s.anio, s.mes, ?);";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdUsuario());
            ps.setInt(2, p.getIdCategoria());
            ps.setInt(3, p.getMes().getYear());
            ps.setInt(4, p.getMes().getMonthValue());
            ps.setBigDecimal(5, p.getMontoLimite());
            ps.setBigDecimal(6, p.getMontoLimite());
            ps.executeUpdate();
        }
    }

    /** Presupuestos del usuario en el mes, con lo gastado. */
    public List<Presupuesto> listar(int idUsuario, YearMonth mes) throws SQLException {
        return consultar(CON_GASTADO + "ORDER BY c.nombre", idUsuario, mes);
    }

    /** Solo los presupuestos del mes en que lo gastado pasó el límite (alerta). */
    public List<Presupuesto> listarExcedidos(int idUsuario, YearMonth mes) throws SQLException {
        String sql = "SELECT * FROM (" + CON_GASTADO + ") t WHERE t.gastado > t.montoLimite ORDER BY t.nombre";
        return consultar(sql, idUsuario, mes);
    }

    /** Elimina el presupuesto del usuario. */
    public void eliminar(int idUsuario, int idPresupuesto) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Presupuesto WHERE idPresupuesto = ? AND idUsuario = ?")) {
            ps.setInt(1, idPresupuesto);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private List<Presupuesto> consultar(String sql, int idUsuario, YearMonth mes) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(mes.atDay(1)));
            ps.setDate(2, Date.valueOf(mes.plusMonths(1).atDay(1)));
            ps.setInt(3, idUsuario);
            ps.setInt(4, mes.getYear());
            ps.setInt(5, mes.getMonthValue());
            try (ResultSet rs = ps.executeQuery()) {
                List<Presupuesto> lista = new ArrayList<>();
                while (rs.next()) {
                    Presupuesto p = new Presupuesto(idUsuario, rs.getInt("idCategoria"), mes, rs.getBigDecimal("montoLimite"));
                    p.setIdPresupuesto(rs.getInt("idPresupuesto"));
                    p.setNombreCategoria(rs.getString("nombre"));
                    p.setGastado(rs.getBigDecimal("gastado"));
                    lista.add(p);
                }
                return lista;
            }
        }
    }
}
