package edu.uni.studentsync.datos;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Prueba de transacción real del pago de deuda (CT-04, para la entrega): el UPDATE de la deuda
 * se ejecuta y luego falla el INSERT del gasto (método de pago fuera del CHECK). La deuda debe
 * quedar exactamente igual. Usa una deuda pendiente de 02_datos.sql y no deja cambios.
 */
class TransaccionDeudaTest extends PruebaIntegracionBD {

    @Test
    void unErrorAMitadDelPagoNoDejaNadaAMedias() throws SQLException {
        con.setAutoCommit(true); // fuera de la transacción de la base de pruebas: aún no hay cambios
        try {
            int[] deuda = deudaPendiente();
            assumeTrue(deuda != null, "No hay deudas pendientes en la BD de prueba");
            BigDecimal pagadoAntes = montoPagado(deuda[0]);
            int gastosAntes = contarGastos(deuda[1]);

            assertThrows(SQLException.class, () -> new DeudaDAO()
                    .registrarPago(deuda[1], deuda[0], new BigDecimal("1.00"), LocalDate.now(), "Bitcoin"));

            assertEquals(pagadoAntes, montoPagado(deuda[0]), "el UPDATE de la deuda debió deshacerse");
            assertEquals(gastosAntes, contarGastos(deuda[1]));
        } finally {
            con.setAutoCommit(false); // la base de pruebas hace rollback al terminar
        }
    }

    /** {idDeuda, idUsuario} de una deuda con saldo, o null. */
    private int[] deudaPendiente() throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT TOP 1 idDeuda, idUsuario FROM Deuda WHERE estado = 'Pendiente' AND montoTotal - montoPagado >= 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? new int[]{rs.getInt(1), rs.getInt(2)} : null;
        }
    }

    private BigDecimal montoPagado(int idDeuda) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT montoPagado FROM Deuda WHERE idDeuda = ?")) {
            ps.setInt(1, idDeuda);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private int contarGastos(int idUsuario) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Movimiento WHERE idUsuario = ?")) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
