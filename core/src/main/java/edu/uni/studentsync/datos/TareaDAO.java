package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Origen;
import edu.uni.studentsync.modelo.Tarea;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla Tarea: pendientes con check y fecha límite opcional. */
public class TareaDAO {

    private static final String COLUMNAS = "idTarea, idUsuario, idCategoria, titulo, fechaLimite, completada, origen";
    private static final String SELECT = "SELECT " + COLUMNAS + " FROM Tarea WHERE idUsuario = ? AND completada = 0 ";
    private static final String ORDEN_PENDIENTES = "ORDER BY CASE WHEN fechaLimite IS NULL THEN 1 ELSE 0 END, fechaLimite, idTarea";

    /** Inserta la tarea y devuelve su id generado. */
    public int registrar(Tarea t) throws SQLException {
        String sql = "INSERT INTO Tarea (idUsuario, idCategoria, titulo, fechaLimite, origen) VALUES (?, ?, ?, ?, ?)";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getIdUsuario());
            if (t.getIdCategoria() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, t.getIdCategoria());
            }
            ps.setString(3, t.getTitulo());
            ps.setTimestamp(4, t.getFechaLimite() == null ? null : Timestamp.valueOf(t.getFechaLimite()));
            ps.setString(5, t.getOrigen().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                t.setIdTarea(id);
                return id;
            }
        }
    }

    /** Actualiza el título y la fecha límite de la tarea (solo si pertenece al usuario). */
    public boolean actualizar(Tarea t) throws SQLException {
        String sql = "UPDATE Tarea SET titulo = ?, fechaLimite = ? WHERE idTarea = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getTitulo());
            ps.setTimestamp(2, t.getFechaLimite() == null ? null : Timestamp.valueOf(t.getFechaLimite()));
            ps.setInt(3, t.getIdTarea());
            ps.setInt(4, t.getIdUsuario());
            return ps.executeUpdate() == 1;
        }
    }

    /** Devuelve la tarea del usuario o null si no existe o pertenece a otro. */
    public Tarea buscar(int idUsuario, int idTarea) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM Tarea WHERE idTarea = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTarea);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    /** Tareas sin completar: primero las que tienen fecha límite (la más próxima arriba). */
    public List<Tarea> listarPendientes(int idUsuario) throws SQLException {
        return listar(SELECT + ORDEN_PENDIENTES, idUsuario);
    }

    /** Todas las tareas del usuario: primero las pendientes y luego las completadas. */
    public List<Tarea> listarTodas(int idUsuario) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM Tarea WHERE idUsuario = ? "
                + "ORDER BY completada, CASE WHEN fechaLimite IS NULL THEN 1 ELSE 0 END, fechaLimite, idTarea";
        return listar(sql, idUsuario);
    }

    /** Tareas sin completar cuya fecha límite ya pasó. */
    public List<Tarea> listarVencidas(int idUsuario) throws SQLException {
        return listar(SELECT + "AND fechaLimite < SYSDATETIME() ORDER BY fechaLimite", idUsuario);
    }

    /** Marca o desmarca la tarea; guarda la fecha en que se completó. */
    public void marcarCompletada(int idUsuario, int idTarea, boolean completada) throws SQLException {
        String sql = "UPDATE Tarea SET completada = ?, "
                + "fechaCompletada = CASE WHEN ? = 1 THEN SYSDATETIME() ELSE NULL END WHERE idTarea = ? AND idUsuario = ?";
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, completada);
            ps.setBoolean(2, completada);
            ps.setInt(3, idTarea);
            ps.setInt(4, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Elimina la tarea del usuario. */
    public void eliminar(int idUsuario, int idTarea) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Tarea WHERE idTarea = ? AND idUsuario = ?")) {
            ps.setInt(1, idTarea);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private List<Tarea> listar(String sql, int idUsuario) throws SQLException {
        Connection con = ConexionBD.obtener();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Tarea> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs));
                }
                return lista;
            }
        }
    }

    private static Tarea leer(ResultSet rs) throws SQLException {
        Timestamp limite = rs.getTimestamp("fechaLimite");
        Tarea t = new Tarea(rs.getInt("idUsuario"), rs.getString("titulo"),
                limite == null ? null : limite.toLocalDateTime());
        t.setIdTarea(rs.getInt("idTarea"));
        int idCategoria = rs.getInt("idCategoria");
        t.setIdCategoria(rs.wasNull() ? null : idCategoria);
        t.setCompletada(rs.getBoolean("completada"));
        t.setOrigen(Origen.valueOf(rs.getString("origen")));
        return t;
    }
}
