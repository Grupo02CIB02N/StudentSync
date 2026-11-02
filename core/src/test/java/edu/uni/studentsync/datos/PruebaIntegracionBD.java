package edu.uni.studentsync.datos;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Base para las pruebas de integración de los DAO.
 * - Si no hay config.properties o SQL Server no responde (por ejemplo, en la CI),
 *   las pruebas se marcan como omitidas en lugar de fallar.
 * - Cada prueba corre dentro de una transacción que se deshace al final:
 *   la BD queda igual que antes de ejecutar las pruebas.
 */
public abstract class PruebaIntegracionBD {

    private static Boolean disponible;

    protected Connection con;

    @BeforeEach
    void abrirTransaccion() throws SQLException {
        assumeTrue(bdDisponible(), "SQL Server no disponible: prueba de integración omitida");
        con = ConexionBD.obtener();
        con.setAutoCommit(false);
    }

    @AfterEach
    void deshacerCambios() throws SQLException {
        if (con != null) {
            con.rollback();
            con.setAutoCommit(true);
        }
    }

    private static synchronized boolean bdDisponible() {
        if (disponible == null) {
            try {
                disponible = ConexionBD.obtener().isValid(5);
            } catch (SQLException | IllegalStateException ex) {
                disponible = false;
            }
        }
        return disponible;
    }
}
