package edu.uni.studentsync.modelo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Reglas de GastoFijo, Deuda y Presupuesto (sin BD). */
class FinanzasModeloTest {

    @Test
    void elPagoDeUnaDeudaNoPuedeSuperarElSaldo() {
        Deuda d = new Deuda(1, "Hermano", new BigDecimal("150.00"), null);
        d.setMontoPagado(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("100.00"), d.saldo());
        assertDoesNotThrow(() -> d.validarPago(new BigDecimal("100.00")));
        assertEquals("El pago supera el saldo de S/ 100.00.",
                assertThrows(IllegalArgumentException.class, () -> d.validarPago(new BigDecimal("100.01"))).getMessage());
        assertThrows(IllegalArgumentException.class, () -> d.validarPago(BigDecimal.ZERO));
        d.setEstado(Deuda.Estado.Pagada);
        assertThrows(IllegalArgumentException.class, () -> d.validarPago(BigDecimal.ONE));
    }

    @Test
    void presupuestoExcedidoYPorcentaje() {
        Presupuesto p = new Presupuesto(1, 6, YearMonth.of(2026, 11), new BigDecimal("30.00"));
        p.setGastado(new BigDecimal("35.00"));
        assertTrue(p.estaExcedido());
        assertEquals(117, p.porcentajeUsado());
        p.setGastado(new BigDecimal("30.00"));
        assertFalse(p.estaExcedido(), "llegar justo al límite no es excederlo");
    }

    @Test
    void gastoFijoDelDia31EnUnMesDe30SePagaElUltimoDia() {
        GastoFijo g = new GastoFijo(1, "Alquiler", new BigDecimal("300"), 31);
        assertEquals(LocalDate.of(2026, 11, 30), g.fechaDePago(YearMonth.of(2026, 11)));
        assertEquals(LocalDate.of(2026, 12, 31), g.fechaDePago(YearMonth.of(2026, 12)));
        assertThrows(IllegalArgumentException.class, () -> new GastoFijo(1, "x", BigDecimal.TEN, 32));
    }
}
