package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** Pruebas de integración de MovimientoDAO (requieren SQL Server; ver PruebaIntegracionBD). CP-03. */
class MovimientoDAOTest extends PruebaIntegracionBD {

    private static final YearMonth MES = YearMonth.of(2030, 3);

    private final MovimientoDAO dao = new MovimientoDAO();
    private int idUsuario;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_mov", "Prueba", "prueba.mov@uni.pe", "clave123".toCharArray());
    }

    @Test
    void listarDelMesBalanceYEliminar() throws SQLException {
        dao.registrar(new Ingreso(idUsuario, new BigDecimal("200.00"), MES.atDay(1), "Propina"));
        int idGasto = dao.registrar(new Gasto(idUsuario, new BigDecimal("15.00"), MES.atDay(10), "Almuerzo", "Yape"));
        dao.registrar(new Gasto(idUsuario, new BigDecimal("99.00"), MES.plusMonths(1).atDay(1), "Otro mes", null));

        List<Movimiento> mes = dao.listarDelMes(idUsuario, MES);
        assertEquals(2, mes.size());
        Gasto gasto = assertInstanceOf(Gasto.class, mes.get(0), "el más reciente primero");
        assertEquals("Yape", gasto.getMetodoPago());
        assertEquals(new BigDecimal("185.00"), dao.balanceDelMes(idUsuario, MES));

        dao.eliminar(idUsuario, idGasto);
        assertEquals(new BigDecimal("200.00"), dao.balanceDelMes(idUsuario, MES));
        assertEquals(LocalDate.of(2030, 3, 1), dao.listarDelMes(idUsuario, MES).get(0).getFecha());
    }
}
