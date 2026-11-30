package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Tarea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @Test
    void actualizarModificaTituloYFechaYFiltraPorUsuario() throws SQLException {
        LocalDateTime fechaInicial = LocalDateTime.of(2026, 12, 1, 23, 59);
        LocalDateTime fechaNueva = LocalDateTime.of(2026, 12, 5, 18, 0);
        int id = dao.registrar(new Tarea(idUsuario, "Repasar SQL", fechaInicial));

        Tarea editada = new Tarea(idUsuario, "Repasar JDBC y DAO", fechaNueva);
        editada.setIdTarea(id);
        assertTrue(dao.actualizar(editada));

        Tarea guardada = dao.buscar(idUsuario, id);
        assertEquals("Repasar JDBC y DAO", guardada.getTitulo());
        assertEquals(fechaNueva, guardada.getFechaLimite());

        Tarea sinFecha = new Tarea(idUsuario, "Repasar sin fecha", null);
        sinFecha.setIdTarea(id);
        assertTrue(dao.actualizar(sinFecha));
        assertNull(dao.buscar(idUsuario, id).getFechaLimite());

        int otroUsuario = new UsuarioDAO().registrar("otro_tarea", "Otro", "otro.tarea@uni.pe", "clave123".toCharArray());
        Tarea ajena = new Tarea(otroUsuario, "Alterada", fechaNueva);
        ajena.setIdTarea(id);
        assertFalse(dao.actualizar(ajena));
        assertNull(dao.buscar(otroUsuario, id));
        assertEquals("Repasar sin fecha", dao.buscar(idUsuario, id).getTitulo());
    }

    @Test
    void listarTodasIncluyePendientesYCompletadasSoloDelUsuario() throws SQLException {
        int idPendiente = dao.registrar(new Tarea(idUsuario, "Pendiente", null));
        int idHecha = dao.registrar(new Tarea(idUsuario, "Completada", null));
        dao.marcarCompletada(idUsuario, idHecha, true);

        int otroUsuario = new UsuarioDAO().registrar("tercer_tarea", "Tercero", "tercer.tarea@uni.pe", "clave123".toCharArray());
        dao.registrar(new Tarea(otroUsuario, "Tarea ajena", null));

        assertEquals(List.of("Pendiente"), dao.listarPendientes(idUsuario).stream().map(Tarea::getTitulo).toList());
        List<Tarea> todas = dao.listarTodas(idUsuario);
        assertEquals(List.of("Pendiente", "Completada"), todas.stream().map(Tarea::getTitulo).toList());
        assertFalse(todas.get(0).isCompletada());
        assertTrue(todas.get(1).isCompletada());
        assertEquals(idPendiente, todas.get(0).getIdTarea());
    }
}
