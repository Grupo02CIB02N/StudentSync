package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.modelo.Deuda;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Formato de la interfaz: montos, fechas, colores de uso, avance y saludos (sin pantalla ni BD). */
class FormatoInterfazTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 2); // lunes

    @Test
    void montosConSignoYFechasCortas() {
        assertEquals("+ S/ 350.00", Celdas.montoConSigno(new BigDecimal("350")));
        assertEquals("− S/ 28.50", Celdas.montoConSigno(new BigDecimal("-28.5")));
        assertEquals("Lun 2 nov", Celdas.fecha(HOY));
        assertEquals("Hoy", Celdas.faltan(HOY, HOY));
        assertEquals("Mañana", Celdas.faltan(HOY.plusDays(1), HOY));
        assertEquals("En 3 días", Celdas.faltan(HOY.plusDays(3), HOY));
        assertEquals("Hace 2 días", Celdas.faltan(HOY.minusDays(2), HOY));
    }

    @Test
    void elUsoDeUnPresupuestoCambiaDeColorYEstado() {
        assertEquals("uso-ok", Celdas.claseUso(79));
        assertEquals("uso-alerta", Celdas.claseUso(80));
        assertEquals("uso-alerta", Celdas.claseUso(100));
        assertEquals("uso-excedido", Celdas.claseUso(101));
        assertEquals("Al día", PresupuestosController.estado(47));
        assertEquals("En riesgo", PresupuestosController.estado(99));
        assertEquals("Excedido", PresupuestosController.estado(117));
    }

    @Test
    void avanceDeUnaDeudaYPartesDelGasto() {
        Deuda d = new Deuda(1, "Hermano", new BigDecimal("150.00"), null);
        assertEquals(0, DeudasController.avance(d));
        d.setMontoPagado(new BigDecimal("100.00"));
        assertEquals(66, DeudasController.avance(d), "se redondea hacia abajo: no se muestra 67 % sin haberlo pagado");
        assertEquals(52, ResumenController.porcentaje(new BigDecimal("520.50"), new BigDecimal("1001.00")));
        assertEquals(0, ResumenController.porcentaje(BigDecimal.ONE, BigDecimal.ZERO));
    }

    @Test
    void saludoInicialesYColorDeCategoria() {
        assertEquals("Buenos días", ResumenController.saludo(LocalTime.of(8, 0)));
        assertEquals("Buenas tardes", ResumenController.saludo(LocalTime.of(15, 30)));
        assertEquals("Buenas noches", ResumenController.saludo(LocalTime.of(21, 0)));
        assertEquals("Buenas noches", ResumenController.saludo(LocalTime.of(1, 0)));
        assertEquals("ED", PrincipalController.iniciales("Estudiante  Demo"));
        assertEquals("A", PrincipalController.iniciales("Ana"));
        assertEquals(Celdas.colorDe("Comida"), Celdas.colorDe(" comida "), "mismo nombre, mismo color");
    }
}
