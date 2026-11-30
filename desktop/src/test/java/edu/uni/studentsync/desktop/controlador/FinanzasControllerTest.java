package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.modelo.Gasto;
import edu.uni.studentsync.modelo.Ingreso;
import edu.uni.studentsync.modelo.Movimiento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas unitarias del filtro en memoria de movimientos (FinanzasController). */
class FinanzasControllerTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 15);
    private static final Map<Integer, String> CATEGORIAS = Map.of(
            1, "Comida",
            2, "Transporte",
            3, "Ingresos varios"
    );

    private static Movimiento gasto(String desc, Integer idCategoria) {
        Gasto g = new Gasto(1, new BigDecimal("15.00"), FECHA, desc, "Efectivo");
        g.setIdCategoria(idCategoria);
        return g;
    }

    private static Movimiento ingreso(String desc, Integer idCategoria) {
        Ingreso i = new Ingreso(1, new BigDecimal("100.00"), FECHA, desc);
        i.setIdCategoria(idCategoria);
        return i;
    }

    @Test
    void sinFiltrosActivosDevuelveTodosLosMovimientos() {
        List<Movimiento> todos = List.of(
                gasto("Almuerzo", 1),
                ingreso("Propina", 3),
                gasto("Sin cat", null)
        );

        assertEquals(todos, FinanzasController.filtrar(todos, FinanzasController.TODOS_TIPOS,
                FinanzasController.TODAS_CATEGORIAS, CATEGORIAS));
        assertEquals(todos, FinanzasController.filtrar(todos, null, null, CATEGORIAS));
    }

    @Test
    void filtraPorTipoYPorCategoriaDeFormaCombinada() {
        Movimiento almuerzo = gasto("Almuerzo", 1);
        Movimiento taxi = gasto("Taxi", 2);
        Movimiento propina = ingreso("Propina", 3);
        Movimiento extra = ingreso("Extra comida", 1);
        List<Movimiento> lista = List.of(almuerzo, taxi, propina, extra);

        assertEquals(List.of(almuerzo, taxi),
                FinanzasController.filtrar(lista, "Gasto", FinanzasController.TODAS_CATEGORIAS, CATEGORIAS));
        assertEquals(List.of(propina, extra),
                FinanzasController.filtrar(lista, "Ingreso", FinanzasController.TODAS_CATEGORIAS, CATEGORIAS));
        assertEquals(List.of(almuerzo, extra),
                FinanzasController.filtrar(lista, FinanzasController.TODOS_TIPOS, "Comida", CATEGORIAS));
        assertEquals(List.of(almuerzo),
                FinanzasController.filtrar(lista, "Gasto", "Comida", CATEGORIAS));
        assertTrue(FinanzasController.filtrar(lista, "Ingreso", "Transporte", CATEGORIAS).isEmpty());
    }

    @Test
    void filtraMovimientosSinCategoriaCuandoEsNullODesconocida() {
        Movimiento sinCat = gasto("Varios", null);
        Movimiento catDesconocida = gasto("Antiguo", 99);
        Movimiento conCat = gasto("Menú", 1);
        List<Movimiento> lista = List.of(sinCat, catDesconocida, conCat);

        assertEquals(List.of(sinCat, catDesconocida),
                FinanzasController.filtrar(lista, FinanzasController.TODOS_TIPOS,
                        FinanzasController.SIN_CATEGORIA, CATEGORIAS));
    }
}
