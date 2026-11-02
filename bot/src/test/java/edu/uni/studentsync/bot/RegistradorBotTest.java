package edu.uni.studentsync.bot;

import edu.uni.studentsync.bot.interpretacion.Interpretacion;
import edu.uni.studentsync.datos.ConexionBD;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Confirmar varios ítems del bot es todo o nada (CT-03, criterio de la ficha de I2).
 * Requiere SQL Server; sin BD se omite. No deja datos: la prueba que falla no guarda nada
 * y la que funciona se deshace con rollback.
 */
class RegistradorBotTest {

    private final LocalDate hoy = LocalDate.now();
    private Connection con;
    private int idUsuario;

    @BeforeEach
    void conectar() throws SQLException {
        try {
            con = ConexionBD.obtener();
            assumeTrue(con.isValid(5));
        } catch (SQLException | IllegalStateException ex) {
            assumeTrue(false, "SQL Server no disponible: prueba omitida");
        }
        try (PreparedStatement ps = con.prepareStatement("SELECT MIN(idUsuario) FROM Usuario");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            idUsuario = rs.getInt(1);
        }
    }

    /** Un examen, una tarea y un gasto; el monto del gasto puede no caber en DECIMAL(10,2). */
    private static Interpretacion tresItems(double montoGasto) {
        Interpretacion i = new Interpretacion();
        Interpretacion.Item examen = new Interpretacion.Item();
        examen.tipo = "examen";
        examen.titulo = "Prueba transacción bot";
        examen.fecha = "2030-03-04";
        examen.horaInicio = "08:00";
        Interpretacion.Item tarea = new Interpretacion.Item();
        tarea.tipo = "tarea";
        tarea.titulo = "Prueba transacción bot";
        Interpretacion.Item gasto = new Interpretacion.Item();
        gasto.tipo = "gasto";
        gasto.titulo = "Prueba transacción bot";
        gasto.monto = montoGasto;
        i.items.add(examen);
        i.items.add(tarea);
        i.items.add(gasto);
        return i;
    }

    @Test
    void siFallaElTercerItemNoQuedaNinguno() throws SQLException {
        int antes = contarRegistrosDePrueba();

        assertThrows(SQLException.class, () -> new RegistradorBot().registrar(tresItems(1_000_000_000), idUsuario, hoy));

        assertEquals(antes, contarRegistrosDePrueba(), "el examen y la tarea debieron deshacerse");
    }

    @Test
    void siTodosSonValidosSeGuardanLosTres() throws SQLException {
        con.setAutoCommit(false); // transacción externa: enTransaccion se une y aquí se deshace todo
        try {
            int antes = contarRegistrosDePrueba();
            assertEquals(3, new RegistradorBot().registrar(tresItems(12.5), idUsuario, hoy));
            assertEquals(antes + 3, contarRegistrosDePrueba());
        } finally {
            con.rollback();
            con.setAutoCommit(true);
        }
    }

    private int contarRegistrosDePrueba() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM Actividad WHERE idUsuario = ? AND titulo = N'Prueba transacción bot') "
                + "+ (SELECT COUNT(*) FROM Tarea WHERE idUsuario = ? AND titulo = N'Prueba transacción bot') "
                + "+ (SELECT COUNT(*) FROM Movimiento WHERE idUsuario = ? AND descripcion = N'Prueba transacción bot')";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
