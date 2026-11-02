package edu.uni.studentsync.datos;

import edu.uni.studentsync.config.Configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Punto único de conexión a SQL Server (patrón Singleton, Guía 5).
 * Las credenciales se leen de config.properties, nunca del código.
 */
public final class ConexionBD {

    private static Connection conexion;

    private ConexionBD() { }

    /** Devuelve la conexión abierta, creándola si no existe o se cerró. */
    public static synchronized Connection obtener() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(
                    Configuracion.obtener("db.url"),
                    Configuracion.obtener("db.usuario"),
                    Configuracion.obtener("db.clave"));
        }
        return conexion;
    }

    /**
     * Ejecuta la operación como una sola transacción: commit si termina bien;
     * rollback y se relanza la excepción si algo falla (todo o nada).
     */
    public static <T> T enTransaccion(OperacionSQL<T> operacion) throws SQLException {
        return enTransaccion(obtener(), operacion);
    }

    /** Versión que recibe la conexión; separada para poder probarla sin SQL Server. */
    static <T> T enTransaccion(Connection con, OperacionSQL<T> operacion) throws SQLException {
        if (!con.getAutoCommit()) {
            return operacion.ejecutar(con); // ya hay una transacción abierta: se une a ella
        }
        con.setAutoCommit(false);
        try {
            T resultado = operacion.ejecutar(con);
            con.commit();
            return resultado;
        } catch (SQLException | RuntimeException ex) {
            try {
                con.rollback();
            } catch (SQLException exRollback) {
                ex.addSuppressed(exRollback);
            }
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    }

    /** Cierra la conexión al salir de la aplicación. */
    public static synchronized void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException ex) {
            ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        }
    }
}
