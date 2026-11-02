package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.CapturaBot;
import edu.uni.studentsync.modelo.CapturaBot.Procesador;
import edu.uni.studentsync.modelo.CapturaBot.TipoEntrada;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de CapturaBotDAO (requieren SQL Server; ver PruebaIntegracionBD). */
class CapturaBotDAOTest extends PruebaIntegracionBD {

    private static final String JSON = "{\"t\":\"gasto\",\"m\":12.5,\"d\":\"almuerzo\"}";

    private final CapturaBotDAO dao = new CapturaBotDAO();
    private int idUsuario;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_bot", "Prueba", "prueba.bot@uni.pe", "clave123".toCharArray());
    }

    @Test
    void registrarDejaLaCapturaPendienteConSusTokens() throws SQLException {
        int id = dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Imagen, "AQADprueba", null, JSON,
                Procesador.IA, 742, 96));

        assertTrue(id > 0);
        assertEquals("Pendiente", leer(id, "estado"));
        assertEquals("742", leer(id, "tokensEntrada"));
    }

    @Test
    void resolverGuardaElEstadoFinalYLaFechaUnaSolaVez() throws SQLException {
        int id = dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Texto, null, "gasto 12.50 almuerzo", JSON,
                Procesador.Local, 0, 0));

        dao.resolver(id, "Confirmada");
        dao.resolver(id, "Rechazada"); // ya resuelta: no cambia

        assertEquals("Confirmada", leer(id, "estado"));
        assertNotNull(leer(id, "fechaResolucion"));
    }

    @Test
    void buscarPorArchivoDevuelveLaUltimaNoRechazadaDelUsuario() throws SQLException {
        int rechazada = dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Imagen, "AQADcache", null, JSON,
                Procesador.IA, 700, 90));
        dao.resolver(rechazada, "Rechazada");
        int confirmada = dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Imagen, "AQADcache", null, JSON,
                Procesador.IA, 710, 92));
        dao.resolver(confirmada, "Confirmada");

        CapturaBot cache = dao.buscarPorArchivo(idUsuario, "AQADcache");
        assertNotNull(cache);
        assertEquals(confirmada, cache.getIdCaptura());
        assertEquals(JSON, cache.getJsonInterpretado());
        assertNull(dao.buscarPorArchivo(idUsuario, "AQADnuevo"), "archivo nuevo: no hay caché");
        assertNull(dao.buscarPorArchivo(idUsuario + 1, "AQADcache"), "no se comparte entre usuarios");
    }

    @Test
    void contarLlamadasIAHoyIgnoraLasLocalesYLasDeCache() throws SQLException {
        int antes = dao.contarLlamadasIAHoy(idUsuario);
        dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Voz, "AQADvoz", null, JSON, Procesador.IA, 410, 38));
        dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Texto, null, "gasto 5 pan", JSON, Procesador.Local, 0, 0));
        dao.registrar(new CapturaBot(idUsuario, TipoEntrada.Voz, "AQADvoz", null, JSON, Procesador.Cache, 0, 0));

        assertEquals(antes + 1, dao.contarLlamadasIAHoy(idUsuario));
    }

    private String leer(int idCaptura, String columna) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT estado, tokensEntrada, fechaResolucion FROM CapturaBot WHERE idCaptura = ?")) {
            ps.setInt(1, idCaptura);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString(columna);
            }
        }
    }
}
