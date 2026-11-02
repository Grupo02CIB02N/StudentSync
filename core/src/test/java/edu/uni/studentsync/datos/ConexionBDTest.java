package edu.uni.studentsync.datos;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de ConexionBD.enTransaccion con una conexión simulada
 * (no necesitan SQL Server): las "inserciones" quedan pendientes hasta el commit.
 */
class ConexionBDTest {

    /** Conexión falsa: guarda lo pendiente y lo confirmado, como haría la BD. */
    private static class BDSimulada {
        final List<String> pendientes = new ArrayList<>();
        final List<String> guardadas = new ArrayList<>();
        boolean autoCommit = true;

        Connection conexion() {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, metodo, args) -> {
                        switch (metodo.getName()) {
                            case "getAutoCommit" -> { return autoCommit; }
                            case "setAutoCommit" -> autoCommit = (Boolean) args[0];
                            case "commit" -> { guardadas.addAll(pendientes); pendientes.clear(); }
                            case "rollback" -> pendientes.clear();
                            default -> throw new UnsupportedOperationException(metodo.getName());
                        }
                        return null;
                    });
        }
    }

    @Test
    void siLaSegundaInsercionFallaLaPrimeraNoQuedaGuardada() {
        BDSimulada bd = new BDSimulada();

        assertThrows(SQLException.class, () -> ConexionBD.enTransaccion(bd.conexion(), con -> {
            bd.pendientes.add("primera inserción");
            throw new SQLException("falla la segunda inserción");
        }));

        assertTrue(bd.guardadas.isEmpty(), "la primera inserción debió deshacerse");
        assertTrue(bd.autoCommit, "la conexión debe volver a autoCommit");
    }

    @Test
    void siTodoSaleBienSeConfirmanAmbasInserciones() throws SQLException {
        BDSimulada bd = new BDSimulada();

        int resultado = ConexionBD.enTransaccion(bd.conexion(), con -> {
            bd.pendientes.add("primera inserción");
            bd.pendientes.add("segunda inserción");
            return 2;
        });

        assertEquals(2, resultado);
        assertEquals(List.of("primera inserción", "segunda inserción"), bd.guardadas);
        assertTrue(bd.autoCommit);
    }

    @Test
    void dentroDeUnaTransaccionAbiertaNoHaceCommitPropio() throws SQLException {
        BDSimulada bd = new BDSimulada();
        bd.autoCommit = false; // quien llama ya abrió la transacción

        ConexionBD.enTransaccion(bd.conexion(), con -> bd.pendientes.add("inserción"));

        assertTrue(bd.guardadas.isEmpty(), "el commit le corresponde a quien abrió la transacción");
        assertEquals(List.of("inserción"), bd.pendientes);
    }
}
