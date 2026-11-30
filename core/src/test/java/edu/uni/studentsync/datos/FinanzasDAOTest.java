package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Deuda;
import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.GastoFijo;
import edu.uni.studentsync.modelo.Presupuesto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de GastoFijoDAO, DeudaDAO, PresupuestoDAO y gastoPorCategoria (requieren SQL Server). */
class FinanzasDAOTest extends PruebaIntegracionBD {

    private static final YearMonth MES = YearMonth.of(2030, 3);

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private int idUsuario;
    private int idComida;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_fin", "Prueba", "prueba.fin@uni.pe", "clave123".toCharArray());
        idComida = new CategoriaDAO().registrar(new Categoria(0, idUsuario, "Comida", Categoria.Ambito.Finanzas, null));
    }

    private void gasto(String monto, Integer idCategoria) throws SQLException {
        Gasto g = new Gasto(idUsuario, new BigDecimal(monto), MES.atDay(5), "x", "Efectivo");
        g.setIdCategoria(idCategoria);
        movimientoDAO.registrar(g);
    }

    @Test
    void pagoParcialYPagoFinalPasanLaDeudaAPagadaEInsertanLosGastos() throws SQLException {
        DeudaDAO dao = new DeudaDAO();
        int id = dao.registrar(new Deuda(idUsuario, "Hermano", new BigDecimal("150.00"), MES.atEndOfMonth()));

        assertEquals(Deuda.Estado.Pendiente, dao.registrarPago(idUsuario, id, new BigDecimal("50.00"), MES.atDay(1)));
        assertEquals(Deuda.Estado.Pagada, dao.registrarPago(idUsuario, id, new BigDecimal("100.00"), MES.atDay(2)));

        Deuda d = dao.listar(idUsuario).get(0);
        assertEquals(new BigDecimal("150.00"), d.getMontoPagado());
        assertEquals(new BigDecimal("-150.00"), movimientoDAO.balanceDelMes(idUsuario, MES), "dos gastos por S/ 150");
        assertThrows(IllegalArgumentException.class, () -> dao.registrarPago(idUsuario, id, BigDecimal.ONE, MES.atDay(3)));
    }

    @Test
    void presupuestoSeActualizaConMergeYDetectaElExceso() throws SQLException {
        PresupuestoDAO dao = new PresupuestoDAO();
        dao.guardar(new Presupuesto(idUsuario, idComida, MES, new BigDecimal("50.00")));
        dao.guardar(new Presupuesto(idUsuario, idComida, MES, new BigDecimal("30.00"))); // mismo mes: actualiza
        gasto("35.00", idComida);

        List<Presupuesto> lista = dao.listar(idUsuario, MES);
        assertEquals(1, lista.size());
        assertEquals(new BigDecimal("30.00"), lista.get(0).getMontoLimite());
        assertEquals(new BigDecimal("35.00"), lista.get(0).getGastado());
        assertEquals("Comida", dao.listarExcedidos(idUsuario, MES).get(0).getNombreCategoria());
        assertTrue(dao.listarExcedidos(idUsuario, MES.plusMonths(1)).isEmpty());
    }

    @Test
    void gastoPorCategoriaDeMayorAMenor() throws SQLException {
        gasto("10.00", idComida);
        gasto("15.00", idComida);
        gasto("40.00", null);

        Map<String, BigDecimal> totales = movimientoDAO.gastoPorCategoria(idUsuario, MES);
        assertEquals(List.of("Sin categoría", "Comida"), List.copyOf(totales.keySet()));
        assertEquals(new BigDecimal("25.00"), totales.get("Comida"));
    }

    @Test
    void gastoFijoSeListaYSeDesactiva() throws SQLException {
        GastoFijoDAO dao = new GastoFijoDAO();
        int id = dao.registrar(new GastoFijo(idUsuario, "Pasaje mensual", new BigDecimal("120.00"), 1));
        assertEquals(1, dao.listar(idUsuario).size());
        dao.desactivar(idUsuario, id);
        assertTrue(dao.listar(idUsuario).isEmpty());
    }

    @Test
    void gastoFijoSeActualizaYFiltraPorUsuario() throws SQLException {
        GastoFijoDAO dao = new GastoFijoDAO();
        int id = dao.registrar(new GastoFijo(idUsuario, "Internet", new BigDecimal("80.00"), 5));

        GastoFijo editado = new GastoFijo(idUsuario, "Internet fibra", new BigDecimal("95.50"), 10);
        editado.setIdGastoFijo(id);
        editado.setIdCategoria(idComida);
        assertTrue(dao.actualizar(editado));

        GastoFijo guardado = dao.buscar(idUsuario, id);
        assertEquals("Internet fibra", guardado.getDescripcion());
        assertEquals(new BigDecimal("95.50"), guardado.getMonto());
        assertEquals(10, guardado.getDiaPago());
        assertEquals(idComida, guardado.getIdCategoria());

        int otroUsuario = new UsuarioDAO().registrar("otro_gf", "Otro", "otro.gf@uni.pe", "clave123".toCharArray());
        GastoFijo ajeno = new GastoFijo(otroUsuario, "Alterado", new BigDecimal("1.00"), 1);
        ajeno.setIdGastoFijo(id);
        assertFalse(dao.actualizar(ajeno));
        assertNull(dao.buscar(otroUsuario, id));
        assertEquals("Internet fibra", dao.buscar(idUsuario, id).getDescripcion());
    }

    @Test
    void deudaActualizaDatosSinCambiarSaldoNiEstado() throws SQLException {
        DeudaDAO dao = new DeudaDAO();
        int id = dao.registrar(new Deuda(idUsuario, "Amigo", new BigDecimal("200.00"), MES.atDay(15)));
        dao.registrarPago(idUsuario, id, new BigDecimal("50.00"), MES.atDay(1));

        assertTrue(dao.actualizarDatos(idUsuario, id, "Amigo de facultad", MES.atDay(25)));
        Deuda actualizada = dao.buscar(idUsuario, id);
        assertEquals("Amigo de facultad", actualizada.getAcreedor());
        assertEquals(MES.atDay(25), actualizada.getFechaVencimiento());
        assertEquals(new BigDecimal("50.00"), actualizada.getMontoPagado());
        assertEquals(new BigDecimal("150.00"), actualizada.saldo());
        assertEquals(Deuda.Estado.Pendiente, actualizada.getEstado());

        int otroUsuario = new UsuarioDAO().registrar("otro_deu", "Otro", "otro.deu@uni.pe", "clave123".toCharArray());
        assertFalse(dao.actualizarDatos(otroUsuario, id, "Intruso", null));
        assertNull(dao.buscar(otroUsuario, id));
        assertEquals("Amigo de facultad", dao.buscar(idUsuario, id).getAcreedor());
    }
}
