package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Origen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void actualizarModificaMovimientoYRecalculaBalance() throws SQLException {
        CategoriaDAO catDao = new CategoriaDAO();
        int idCatComida = catDao.registrar(new Categoria(0, idUsuario, "Comida", Categoria.Ambito.Finanzas, "#E07A2E"));
        int idCatTransporte = catDao.registrar(new Categoria(0, idUsuario, "Transporte", Categoria.Ambito.Finanzas, "#3A86FF"));

        Gasto original = new Gasto(idUsuario, new BigDecimal("15.00"), MES.atDay(10), "Almuerzo", "Efectivo");
        original.setIdCategoria(idCatComida);
        original.setOrigen(Origen.Bot);
        int idGasto = dao.registrar(original);

        Gasto editado = new Gasto(idUsuario, new BigDecimal("24.50"), MES.atDay(12), "Taxi nocturno", "Yape");
        editado.setIdMovimiento(idGasto);
        editado.setIdCategoria(idCatTransporte);
        editado.setOrigen(Origen.Bot);

        assertTrue(dao.actualizar(editado));
        Gasto guardado = assertInstanceOf(Gasto.class, dao.buscar(idUsuario, idGasto));
        assertEquals(new BigDecimal("24.50"), guardado.getMonto());
        assertEquals(MES.atDay(12), guardado.getFecha());
        assertEquals("Taxi nocturno", guardado.getDescripcion());
        assertEquals("Yape", guardado.getMetodoPago());
        assertEquals(idCatTransporte, guardado.getIdCategoria());
        assertEquals(Origen.Bot, guardado.getOrigen());
        assertEquals(new BigDecimal("-24.50"), dao.balanceDelMes(idUsuario, MES));

        Ingreso ingreso = new Ingreso(idUsuario, new BigDecimal("100.00"), MES.atDay(2), "Beca");
        int idIngreso = dao.registrar(ingreso);
        Ingreso ingresoEditado = new Ingreso(idUsuario, new BigDecimal("150.00"), MES.atDay(3), "Beca parcial");
        ingresoEditado.setIdMovimiento(idIngreso);
        assertTrue(dao.actualizar(ingresoEditado));
        assertEquals(new BigDecimal("125.50"), dao.balanceDelMes(idUsuario, MES));
    }

    @Test
    void actualizarFiltraPorIdUsuarioYNoAfectaAOtro() throws SQLException {
        int idMovimiento = dao.registrar(new Gasto(idUsuario, new BigDecimal("18.00"), MES.atDay(5), "Menú", "Efectivo"));
        int otroUsuario = new UsuarioDAO().registrar("otro_mov", "Otro", "otro.mov@uni.pe", "clave123".toCharArray());

        Gasto ajeno = new Gasto(otroUsuario, new BigDecimal("999.00"), MES.atDay(6), "Alterado", "Tarjeta");
        ajeno.setIdMovimiento(idMovimiento);

        assertFalse(dao.actualizar(ajeno));
        assertNull(dao.buscar(otroUsuario, idMovimiento));
        Movimiento intacto = dao.buscar(idUsuario, idMovimiento);
        assertEquals(new BigDecimal("18.00"), intacto.getMonto());
        assertEquals("Menú", intacto.getDescripcion());

        ajeno.setIdMovimiento(999_999);
        assertFalse(dao.actualizar(ajeno));
    }
}
