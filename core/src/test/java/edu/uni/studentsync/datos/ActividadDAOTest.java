package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Evento;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Recurrencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de ActividadDAO (requieren SQL Server; ver PruebaIntegracionBD). CP-01. */
class ActividadDAOTest extends PruebaIntegracionBD {

    private static final LocalDateTime LUNES = LocalDateTime.of(2030, 3, 4, 0, 0);

    private final ActividadDAO dao = new ActividadDAO();
    private int idUsuario;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_act", "Prueba", "prueba.act@uni.pe", "clave123".toCharArray());
    }

    @Test
    void registraYLeeCadaSubclaseConSusDatos() throws SQLException {
        Clase clase = new Clase(idUsuario, "Ingeniería de Software", LUNES.plusHours(8), LUNES.plusHours(10), "R1-201", "Ing. Dávila");
        clase.setCurso("CIB02");
        clase.setRecordatorioMin(30);
        Examen examen = new Examen(idUsuario, "Parcial", "CB102", LUNES.plusDays(2).plusHours(8), LUNES.plusDays(2).plusHours(10));
        examen.setPesoPorcentaje(30);
        dao.registrar(clase);
        dao.registrar(examen);
        dao.registrar(new Evento(idUsuario, "Reunión", LUNES.plusDays(4).plusHours(18), LUNES.plusDays(4).plusHours(19), "Biblioteca"));

        List<Actividad> semana = dao.listarEntre(idUsuario, LUNES, LUNES.plusDays(7));

        assertEquals(3, semana.size());
        Clase leida = assertInstanceOf(Clase.class, semana.get(0));
        assertEquals("CIB02", leida.getCurso());
        assertEquals("R1-201", leida.getAula());
        assertEquals(30, leida.getRecordatorioMin());
        assertEquals(30, assertInstanceOf(Examen.class, semana.get(1)).getPesoPorcentaje());
        assertEquals("Biblioteca", assertInstanceOf(Evento.class, semana.get(2)).getLugar());
    }

    @Test
    void elColorPropioSeGuardaSeEditaYLoHeredanLasOcurrencias() throws SQLException {
        Clase clase = new Clase(idUsuario, "Software", LUNES.plusHours(8), LUNES.plusHours(10), null, null);
        clase.setColor("#c2185b");
        int id = dao.registrarConRecurrencia(clase, Recurrencia.semanal(Set.of(DayOfWeek.MONDAY), LUNES.toLocalDate().plusWeeks(3)));

        List<Actividad> ocurrencias = dao.listarEntre(idUsuario, LUNES, LUNES.plusWeeks(3));
        assertEquals(3, ocurrencias.size());
        assertTrue(ocurrencias.stream().allMatch(a -> "#C2185B".equals(a.getColor())), "toda la serie con el mismo color");

        Actividad guardada = dao.buscar(idUsuario, id);
        guardada.setColor(null); // vuelve al color automático
        dao.actualizar(guardada);
        assertNull(dao.buscar(idUsuario, id).getColor());
    }

    @Test
    void claseLunesYMiercolesPorOchoSemanasApareceEnDieciseisFechas() throws SQLException {
        Clase clase = new Clase(idUsuario, "Software", LUNES.plusHours(8), LUNES.plusHours(10), "R1-201", null);
        Recurrencia r = Recurrencia.semanal(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), LUNES.toLocalDate().plusWeeks(8).minusDays(1));
        int id = dao.registrarConRecurrencia(clase, r);

        List<Actividad> todas = dao.listarEntre(idUsuario, LUNES.minusWeeks(1), LUNES.plusWeeks(10));
        assertEquals(16, todas.size());
        assertTrue(todas.stream().allMatch(a -> a.getIdActividad() == id && a.getInicio().getHour() == 8));
        assertEquals(2, dao.listarEntre(idUsuario, LUNES.plusWeeks(3), LUNES.plusWeeks(4)).size(), "una semana: lun y mié");

        dao.eliminar(idUsuario, id);
        assertTrue(dao.listarEntre(idUsuario, LUNES, LUNES.plusWeeks(10)).isEmpty());
        assertNull(new RecurrenciaDAO().buscarPorActividad(idUsuario, id));
    }

    @Test
    void editarLaSerieCambiaSusDiasYQuitarLaRepeticionBorraElPatron() throws SQLException {
        Clase clase = new Clase(idUsuario, "Química", LUNES.plusHours(8), LUNES.plusHours(10), null, null);
        int id = dao.registrarConRecurrencia(clase, Recurrencia.semanal(Set.of(DayOfWeek.MONDAY), LUNES.toLocalDate().plusWeeks(3)));
        int patronAnterior = clase.getIdRecurrencia();

        Clase editada = new Clase(idUsuario, "Química General", LUNES.plusHours(9), LUNES.plusHours(11), null, null);
        editada.setIdActividad(id);
        dao.actualizarConRecurrencia(editada, Recurrencia.semanal(Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
                LUNES.toLocalDate().plusWeeks(3)));
        List<Actividad> semana = dao.listarEntre(idUsuario, LUNES, LUNES.plusWeeks(1));
        assertEquals(2, semana.size(), "lunes y viernes");
        assertEquals("Química General", semana.get(1).getTitulo());
        assertEquals(9, semana.get(1).getInicio().getHour());
        assertEquals(0, contarRecurrencia(patronAnterior), "el patrón anterior se borró");

        dao.actualizarConRecurrencia(editada, null);
        assertEquals(1, dao.listarEntre(idUsuario, LUNES, LUNES.plusWeeks(4)).size(), "ya no se repite");
    }

    private int contarRecurrencia(int idRecurrencia) throws SQLException {
        try (var ps = con.prepareStatement("SELECT COUNT(*) FROM Recurrencia WHERE idRecurrencia = ?")) {
            ps.setInt(1, idRecurrencia);
            try (var rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Test
    void conRecordatorioEntreDevuelveLaOcurrenciaCuyoAvisoCaeEnElMinuto() throws SQLException {
        Clase clase = new Clase(idUsuario, "Física", LUNES.plusHours(10), LUNES.plusHours(12), null, null);
        clase.setRecordatorioMin(30);
        dao.registrarConRecurrencia(clase, Recurrencia.semanal(Set.of(DayOfWeek.MONDAY), null));

        LocalDateTime avisoSegundaSemana = LUNES.plusWeeks(1).plusHours(9).plusMinutes(30);
        List<Actividad> avisos = delUsuario(dao.conRecordatorioEntre(avisoSegundaSemana, avisoSegundaSemana.plusMinutes(1)));
        assertEquals(1, avisos.size());
        assertEquals(LUNES.plusWeeks(1).plusHours(10), avisos.get(0).getInicio());
        assertTrue(delUsuario(dao.conRecordatorioEntre(avisoSegundaSemana.plusMinutes(1), avisoSegundaSemana.plusMinutes(2))).isEmpty(),
                "un minuto después ya no toca avisar");
    }

    private List<Actividad> delUsuario(List<Actividad> todas) {
        return todas.stream().filter(a -> a.getIdUsuario() == idUsuario).toList();
    }

    @Test
    void actualizarYEliminarSoloAfectanAlDueno() throws SQLException {
        Evento evento = new Evento(idUsuario, "Reunión", LUNES.plusHours(9), LUNES.plusHours(10), null);
        int id = dao.registrar(evento);

        Evento cambiado = new Evento(idUsuario, "Reunión de grupo", LUNES.plusHours(11), LUNES.plusHours(12), "Sala 3");
        cambiado.setIdActividad(id);
        dao.actualizar(cambiado);
        dao.eliminar(idUsuario + 1, id); // otro usuario: no debe borrar nada

        Actividad leida = dao.listarEntre(idUsuario, LUNES, LUNES.plusDays(1)).get(0);
        assertEquals("Reunión de grupo", leida.getTitulo());
        assertEquals(LUNES.plusHours(11), leida.getInicio());

        dao.eliminar(idUsuario, id);
        assertTrue(dao.listarEntre(idUsuario, LUNES, LUNES.plusDays(1)).isEmpty());
    }
}
