package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Tarea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de TareaDAO (requieren SQL Server; ver PruebaIntegracionBD). HU-05. */
class TareaDAOTest extends PruebaIntegracionBD {

    private final TareaDAO dao = new TareaDAO();
    private int idUsuario;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_tarea", "Prueba", "prueba.tarea@uni.pe", "clave123".toCharArray());
    }

    @Test
    void pendientesOrdenadasPorFechaYVencidasAparte() throws SQLException {
        LocalDateTime ahora = LocalDateTime.now();
        dao.registrar(new Tarea(idUsuario, "Sin fecha", null));
        dao.registrar(new Tarea(idUsuario, "Para mañana", ahora.plusDays(1)));
        dao.registrar(new Tarea(idUsuario, "Vencida", ahora.minusDays(1)));

        List<Tarea> pendientes = dao.listarPendientes(idUsuario);
        assertEquals(List.of("Vencida", "Para mañana", "Sin fecha"), pendientes.stream().map(Tarea::getTitulo).toList());
        assertEquals(List.of("Vencida"), dao.listarVencidas(idUsuario).stream().map(Tarea::getTitulo).toList());
    }

    @Test
    void marcarCompletadaLaSacaDePendientesYSePuedeDesmarcar() throws SQLException {
        int id = dao.registrar(new Tarea(idUsuario, "Leer capítulo 3", null));

        dao.marcarCompletada(idUsuario, id, true);
        assertTrue(dao.listarPendientes(idUsuario).isEmpty());

        dao.marcarCompletada(idUsuario, id, false);
        assertEquals(1, dao.listarPendientes(idUsuario).size());

        dao.eliminar(idUsuario, id);
        assertTrue(dao.listarPendientes(idUsuario).isEmpty());
    }
}
