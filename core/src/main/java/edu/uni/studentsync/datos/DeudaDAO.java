package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Deuda;
import edu.uni.studentsync.modelo.Gasto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla Deuda; el pago es una operación transaccional. */
public class DeudaDAO {

    private static final String SELECT = "SELECT idDeuda, acreedor, montoTotal, montoPagado, fechaVencimiento, estado "
            + "FROM Deuda WHERE idUsuario = ? ";

    /** Deudas del usuario: primero las pendientes, por fecha de vencimiento. */
    public List<Deuda> listar(int idUsuario) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(SELECT
                + "ORDER BY CASE estado WHEN 'Pendiente' THEN 0 ELSE 1 END, fechaVencimiento, idDeuda")) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Deuda> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs, idUsuario));
                }
                return lista;
            }
        }
    }

    /** Inserta la deuda (sin pagos) y devuelve su id generado. */
    public int registrar(Deuda d) throws SQLException {
        String sql = "INSERT INTO Deuda (idUsuario, acreedor, montoTotal, fechaVencimiento) VALUES (?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getIdUsuario());
            ps.setString(2, d.getAcreedor());
            ps.setBigDecimal(3, d.getMontoTotal());
            ps.setDate(4, d.getFechaVencimiento() == null ? null : Date.valueOf(d.getFechaVencimiento()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                d.setIdDeuda(id);
                return id;
            }
        }
    }

    /** Devuelve la deuda del usuario o null si no existe o pertenece a otro. */
    public Deuda buscar(int idUsuario, int idDeuda) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(SELECT + "AND idDeuda = ?")) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idDeuda);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs, idUsuario) : null;
            }
        }
    }

    /**
     * Actualiza el acreedor y la fecha de vencimiento de una deuda sin modificar el monto pagado,
     * el total ni el estado (solo si pertenece al usuario).
     */
    public boolean actualizarDatos(int idUsuario, int idDeuda, String acreedor, LocalDate fechaVencimiento)
            throws SQLException {
        if (acreedor == null || acreedor.isBlank()) {
            throw new IllegalArgumentException("Indique a quién le debe.");
        }
        String sql = "UPDATE Deuda SET acreedor = ?, fechaVencimiento = ? WHERE idDeuda = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, acreedor.trim());
            ps.setDate(2, fechaVencimiento == null ? null : Date.valueOf(fechaVencimiento));
            ps.setInt(3, idDeuda);
            ps.setInt(4, idUsuario);
            return ps.executeUpdate() == 1;
        }
    }

    /** Registra un pago en efectivo. Ver {@link #registrarPago(int, int, BigDecimal, LocalDate, String)}. */
    public Deuda.Estado registrarPago(int idUsuario, int idDeuda, BigDecimal monto, LocalDate fecha) throws SQLException {
        return registrarPago(idUsuario, idDeuda, monto, fecha, "Efectivo");
    }

    /**
     * Registra un pago en una sola transacción: suma a montoPagado, pasa la deuda a Pagada si se
     * completa e inserta el Gasto correspondiente. Si un paso falla, no queda nada a medias.
     * Devuelve el estado en que queda la deuda.
     */
    public Deuda.Estado registrarPago(int idUsuario, int idDeuda, BigDecimal monto, LocalDate fecha, String metodoPago)
            throws SQLException {
        return ConexionBD.enTransaccion(con -> {
            Deuda d = buscarBloqueando(con, idUsuario, idDeuda);
            if (d == null) {
                throw new IllegalArgumentException("La deuda no existe.");
            }
            d.validarPago(monto);
            boolean completa = monto.compareTo(d.saldo()) == 0;
            try (PreparedStatement ps = con.prepareStatement("UPDATE Deuda SET montoPagado = montoPagado + ?, estado = ? "
                    + "WHERE idDeuda = ? AND idUsuario = ?")) {
                ps.setBigDecimal(1, monto);
                ps.setString(2, completa ? "Pagada" : "Pendiente");
                ps.setInt(3, idDeuda);
                ps.setInt(4, idUsuario);
                ps.executeUpdate();
            }
            new MovimientoDAO().registrar(new Gasto(idUsuario, monto, fecha, "Pago de deuda: " + d.getAcreedor(), metodoPago));
            return completa ? Deuda.Estado.Pagada : Deuda.Estado.Pendiente;
        });
    }

    /** Lee la deuda bloqueando la fila hasta el fin de la transacción (evita dos pagos simultáneos). */
    private Deuda buscarBloqueando(Connection con, int idUsuario, int idDeuda) throws SQLException {
        String sql = "SELECT idDeuda, acreedor, montoTotal, montoPagado, fechaVencimiento, estado "
                + "FROM Deuda WITH (UPDLOCK, ROWLOCK) WHERE idUsuario = ? AND idDeuda = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idDeuda);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs, idUsuario) : null;
            }
        }
    }

    private static Deuda leer(ResultSet rs, int idUsuario) throws SQLException {
        Date vence = rs.getDate("fechaVencimiento");
        Deuda d = new Deuda(idUsuario, rs.getString("acreedor"), rs.getBigDecimal("montoTotal"),
                vence == null ? null : vence.toLocalDate());
        d.setIdDeuda(rs.getInt("idDeuda"));
        d.setMontoPagado(rs.getBigDecimal("montoPagado"));
        d.setEstado(Deuda.Estado.valueOf(rs.getString("estado")));
        return d;
    }
}
