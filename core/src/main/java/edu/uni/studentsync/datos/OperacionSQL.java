package edu.uni.studentsync.datos;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Bloque de trabajo con la BD que se ejecuta dentro de una transacción
 * (ver ConexionBD.enTransaccion). Se escribe como lambda: con -> { ...; return id; }.
 */
@FunctionalInterface
public interface OperacionSQL<T> {

    /** Ejecuta las sentencias con la conexión recibida y devuelve un resultado. */
    T ejecutar(Connection con) throws SQLException;
}
