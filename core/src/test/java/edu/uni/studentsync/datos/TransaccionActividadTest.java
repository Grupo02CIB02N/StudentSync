package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Evento;
import edu.uni.studentsync.modelo.Recurrencia;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Prueba de transacción real (para la entrega): registrarConRecurrencia con autoCommit activo,
 * es decir, haciendo su propio commit o rollback. Si la actividad falla, la recurrencia
 * insertada antes tampoco debe quedar guardada.
 */
class TransaccionActividadTest extends PruebaIntegracionBD {

    @Test
    void siFallaLaActividadNoQuedaGuardadaLaRecurrencia() throws SQLException {
        con.setAutoCommit(true); // fuera de la transacción de la base de pruebas: aún no hay cambios
        try {
            int antes = contarRecurrencias();
            LocalDateTime inicio = LocalDateTime.of(2030, 3, 4, 8, 0);
            Evento deUsuarioInexistente = new Evento(-1, "Falla por la FK de idUsuario", inicio, inicio.plusHours(1), null);

            assertThrows(SQLException.class, () -> new ActividadDAO()
                    .registrarConRecurrencia(deUsuarioInexistente, Recurrencia.semanal(Set.of(DayOfWeek.MONDAY), null)));

            assertEquals(antes, contarRecurrencias(), "la recurrencia debió deshacerse");
        } finally {
            con.setAutoCommit(false); // la base de pruebas hace rollback al terminar
        }
    }

    private int contarRecurrencias() throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Recurrencia");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
